package com.wms.essential.service.salidas;

import com.wms.essential.domain.*;
import com.wms.essential.exception.WmsException;
import com.wms.essential.repository.*;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
public class OlaPickingService {

    private final OlaRepository olaRepo;
    private final OlaDetalleRepository olaDetalleRepo;
    private final DocumentoSalidaRepository docRepo;
    private final DetalleSalidaRepository detalleRepo;

    // ── Consultas ──

    public Page<Ola> buscar(String codAlmacen, String estado, Pageable pageable) {
        Specification<Ola> spec = (root, query, cb) -> {
            List<Predicate> ps = new ArrayList<>();
            ps.add(cb.equal(root.get("codAlmacen"), codAlmacen));
            if (estado != null && !estado.isBlank())
                ps.add(cb.equal(root.get("codEstado"), estado));
            return cb.and(ps.toArray(new Predicate[0]));
        };
        return olaRepo.findAll(spec, pageable);
    }

    public Ola obtener(Long idOla) {
        return olaRepo.findById(idOla)
                .orElseThrow(() -> WmsException.notFound("Ola", String.valueOf(idOla)));
    }

    public List<String> obtenerDocumentos(Long idOla) {
        return olaDetalleRepo.findByIdOla(idOla).stream()
                .map(OlaDetalle::getNroDocSalida)
                .toList();
    }

    /** Resumen de avance picking por ola */
    public Map<String, Object> obtenerEstado(Long idOla) {
        Ola ola = obtener(idOla);
        List<String> docs = obtenerDocumentos(idOla);

        long totalLineas = 0, pickeadas = 0;
        for (String nroDoc : docs) {
            List<DetalleSalida> detalles = detalleRepo.findByNroDocumento(nroDoc);
            totalLineas += detalles.size();
            pickeadas += detalles.stream().filter(d -> "PK".equals(d.getCodEstado()) || "EP".equals(d.getCodEstado())).count();
        }

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("idOla", ola.getIdOla());
        res.put("nroOla", ola.getNroOla());
        res.put("codEstado", ola.getCodEstado());
        res.put("codOperador", ola.getCodOperador());
        res.put("totalDocumentos", docs.size());
        res.put("totalLineas", totalLineas);
        res.put("lineasPickeadas", pickeadas);
        res.put("porcentajeAvance", totalLineas > 0 ? (int)((pickeadas * 100) / totalLineas) : 0);
        res.put("documentos", docs);
        return res;
    }

    // ── Generar ola ──

    @Transactional
    public Ola generarOla(String codAlmacen, List<String> nrosDocSalida,
                           String tipoOla, Integer prioridad,
                           String codOperador, String codUsuario) {

        if (nrosDocSalida == null || nrosDocSalida.isEmpty())
            throw WmsException.conflict("Debe indicar al menos un pedido para generar la ola");

        // Validar todos los pedidos
        for (String nroDoc : nrosDocSalida) {
            DocumentoSalida doc = docRepo.findById(nroDoc)
                    .orElseThrow(() -> WmsException.notFound("DocumentoSalida", nroDoc));
            if (!"EP".equals(doc.getCodEstado()) && !"LI".equals(doc.getCodEstado()))
                throw WmsException.conflict("El pedido " + nroDoc + " no está en estado EP/LI para picking");
            if (!codAlmacen.equals(doc.getCodAlmacen()))
                throw WmsException.conflict("El pedido " + nroDoc + " no pertenece al almacén " + codAlmacen);
        }

        // Número de ola único vía secuencia PostgreSQL (thread-safe)
        long seq = olaRepo.nextOlaNumero();
        String nroOla = String.format("OLA-%s-%04d", codAlmacen, seq);

        Ola ola = Ola.builder()
                .nroOla(nroOla)
                .codAlmacen(codAlmacen)
                .codEstado("PE")
                .tipoOla(tipoOla != null ? tipoOla : "NORMAL")
                .prioridad(prioridad != null ? prioridad : 5)
                .codOperador(codOperador)
                .codUsuarioCreador(codUsuario)
                .fechaCreacion(Instant.now())
                .build();
        ola = olaRepo.save(ola);

        // Asociar pedidos y cambiar estado
        for (String nroDoc : nrosDocSalida) {
            OlaDetalle od = OlaDetalle.builder()
                    .idOla(ola.getIdOla())
                    .nroDocSalida(nroDoc)
                    .build();
            olaDetalleRepo.save(od);

            DocumentoSalida doc = docRepo.findById(nroDoc).get();
            doc.setCodEstado("PC"); // En proceso de picking en ola
            docRepo.save(doc);
        }

        return ola;
    }

    // ── Iniciar picking ──

    @Transactional
    public Ola iniciarPicking(Long idOla) {
        Ola ola = obtener(idOla);
        if (!"PE".equals(ola.getCodEstado()))
            throw WmsException.conflict("La ola ya fue iniciada o cerrada");
        ola.setCodEstado("EP");
        ola.setFechaInicio(Instant.now());
        return olaRepo.save(ola);
    }

    // ── Confirmar picking de una línea (RF) ──

    @Transactional
    public DetalleSalida confirmarLineaPicking(Long idOla, String nroDocumento,
                                                String nroLinea, BigDecimal cantidadPickeada,
                                                String codOperador) {
        Ola ola = obtener(idOla);
        if (!"EP".equals(ola.getCodEstado()) && !"PE".equals(ola.getCodEstado()))
            throw WmsException.conflict("La ola no está en estado de picking activo");

        // Verificar que el doc pertenece a la ola
        boolean perteneceAOla = olaDetalleRepo.findByIdOla(idOla)
                .stream().anyMatch(od -> od.getNroDocSalida().equals(nroDocumento));
        if (!perteneceAOla)
            throw WmsException.conflict("El documento " + nroDocumento + " no pertenece a esta ola");

        DetalleSalida linea = detalleRepo.findByNroDocumentoAndNroLinea(nroDocumento, nroLinea)
                .orElseThrow(() -> WmsException.notFound("DetalleSalida", nroDocumento + "/" + nroLinea));

        linea.setCantidadPickeada(linea.getCantidadPickeada().add(cantidadPickeada));
        linea.setCodOperador(codOperador);
        if (linea.getCantidadPickeada().compareTo(linea.getCantidadSolicitada()) >= 0)
            linea.setCodEstado("PK");
        detalleRepo.save(linea);

        // Si la ola se inició, actualizar estado
        if ("PE".equals(ola.getCodEstado())) {
            ola.setCodEstado("EP");
            ola.setFechaInicio(Instant.now());
            olaRepo.save(ola);
        }

        // Verificar si toda la ola está pickeada
        verificarCierreOla(idOla);
        return linea;
    }

    // ── Cerrar ola ──

    @Transactional
    public Ola cerrarOla(Long idOla) {
        Ola ola = obtener(idOla);
        if (!"EP".equals(ola.getCodEstado()) && !"PK".equals(ola.getCodEstado()))
            throw WmsException.conflict("Solo se pueden cerrar olas en estado EP o PK");
        ola.setCodEstado("CE");
        ola.setFechaFin(Instant.now());

        // Actualizar estado de documentos a EE (Empacado/Esperando)
        olaDetalleRepo.findByIdOla(idOla).forEach(od -> {
            docRepo.findById(od.getNroDocSalida()).ifPresent(doc -> {
                doc.setCodEstado("EE");
                docRepo.save(doc);
            });
        });

        return olaRepo.save(ola);
    }

    private void verificarCierreOla(Long idOla) {
        List<OlaDetalle> docs = olaDetalleRepo.findByIdOla(idOla);
        boolean todosPickeados = docs.stream().allMatch(od ->
                detalleRepo.findByNroDocumento(od.getNroDocSalida()).stream()
                        .allMatch(d -> "PK".equals(d.getCodEstado()) || "EP".equals(d.getCodEstado()))
        );
        if (todosPickeados) {
            Ola ola = olaRepo.findById(idOla).get();
            ola.setCodEstado("PK");
            olaRepo.save(ola);
        }
    }
}

package com.wms.essential.service.salidas;

import com.wms.essential.domain.*;
import com.wms.essential.exception.WmsException;
import com.wms.essential.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
public class DespachoADMService {

    private final DocumentoSalidaRepository docSalidaRepo;
    private final DetalleSalidaRepository   detalleSalidaRepo;
    private final BultoRepository           bultoRepo;
    private final DetallePackingRepository  detallePackingRepo;

    // ─── Consultas ─────────────────────────────────────────────────────────────

    /** Documentos en proceso de empaque/despacho (EE, EM, ED) */
    public Page<DocumentoSalida> listarPendientes(String codAlmacen, String estado, Pageable pageable) {
        Specification<DocumentoSalida> spec = (root, q, cb) -> {
            List<jakarta.persistence.criteria.Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("codAlmacen"), codAlmacen));
            if (estado != null && !estado.isBlank()) {
                predicates.add(cb.equal(root.get("codEstado"), estado));
            } else {
                predicates.add(root.get("codEstado").in(List.of("EE","EM","ED")));
            }
            return cb.and(predicates.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };
        return docSalidaRepo.findAll(spec, pageable);
    }

    /** Historial de despachos (DE y CE) */
    public Page<DocumentoSalida> historico(String codAlmacen, String desde, String hasta, Pageable pageable) {
        Specification<DocumentoSalida> spec = (root, q, cb) -> {
            List<jakarta.persistence.criteria.Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("codAlmacen"), codAlmacen));
            predicates.add(root.get("codEstado").in(List.of("DE","CE")));
            if (desde != null && !desde.isBlank())
                predicates.add(cb.greaterThanOrEqualTo(root.get("fechaEmision"),
                        java.time.LocalDate.parse(desde)));
            if (hasta != null && !hasta.isBlank())
                predicates.add(cb.lessThanOrEqualTo(root.get("fechaEmision"),
                        java.time.LocalDate.parse(hasta)));
            return cb.and(predicates.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };
        return docSalidaRepo.findAll(spec, pageable);
    }

    public List<Bulto> listarBultos(String nroDocSalida) {
        return bultoRepo.findByNroDocSalidaOrderByFechaCreacionDesc(nroDocSalida);
    }

    public List<DetallePacking> listarItemsBulto(Long idBulto) {
        return detallePackingRepo.findByIdBulto(idBulto);
    }

    // ─── Packing ───────────────────────────────────────────────────────────────

    @Transactional
    public Bulto crearBulto(String nroDocSalida, String codAlmacen, BigDecimal pesoTotal) {
        DocumentoSalida doc = docSalidaRepo.findById(nroDocSalida)
                .orElseThrow(() -> WmsException.notFound("Documento", nroDocSalida));
        if (!"EE".equals(doc.getCodEstado()))
            throw WmsException.conflict("El documento debe estar en estado 'EE' (En Empaque). Estado actual: " + doc.getCodEstado());

        long seq = bultoRepo.countByNroDocSalidaAndCodEstadoNot(nroDocSalida, "X") + 1;
        String codBulto = "BLT-" + nroDocSalida + "-" + String.format("%03d", seq);

        Bulto bulto = Bulto.builder()
                .codBulto(codBulto)
                .nroDocSalida(nroDocSalida)
                .codAlmacen(codAlmacen)
                .pesoTotal(pesoTotal)
                .codEstado("A")
                .build();
        return bultoRepo.save(bulto);
    }

    @Transactional
    public DetallePacking agregarItemBulto(Long idBulto, String nroLinea, BigDecimal cantidadEmpacada) {
        Bulto bulto = bultoRepo.findById(idBulto)
                .orElseThrow(() -> WmsException.notFound("Bulto", String.valueOf(idBulto)));
        if (!"A".equals(bulto.getCodEstado()))
            throw WmsException.conflict("El bulto ya está cerrado o despachado");

        DetalleSalida linea = detalleSalidaRepo.findById(new DetalleSalidaId(bulto.getNroDocSalida(), nroLinea))
                .orElseThrow(() -> WmsException.notFound("Línea", nroLinea));

        BigDecimal yaEmpacado = detallePackingRepo.findByNroDocSalidaAndNroLinea(bulto.getNroDocSalida(), nroLinea)
                .stream().map(DetallePacking::getCantidadEmpacada)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal disponible = linea.getCantidadPickeada().subtract(yaEmpacado);
        if (cantidadEmpacada.compareTo(disponible) > 0)
            throw WmsException.unprocessable("Cantidad a empacar (" + cantidadEmpacada +
                    ") supera la disponible (" + disponible + ")", "cantidadEmpacada");

        DetallePacking item = DetallePacking.builder()
                .idBulto(idBulto)
                .nroDocSalida(bulto.getNroDocSalida())
                .nroLinea(nroLinea)
                .codProducto(linea.getCodProducto())
                .cantidadEmpacada(cantidadEmpacada)
                .build();
        return detallePackingRepo.save(item);
    }

    @Transactional
    public Bulto cerrarBulto(Long idBulto) {
        Bulto bulto = bultoRepo.findById(idBulto)
                .orElseThrow(() -> WmsException.notFound("Bulto", String.valueOf(idBulto)));
        if (!"A".equals(bulto.getCodEstado()))
            throw WmsException.conflict("El bulto ya está cerrado");

        bulto.setCodEstado("C");
        bultoRepo.save(bulto);

        verificarTransicionEmpacado(bulto.getNroDocSalida());
        return bulto;
    }

    /** Si todas las líneas están completamente empacadas → doc pasa a EM */
    private void verificarTransicionEmpacado(String nroDocSalida) {
        List<DetalleSalida> lineas = detalleSalidaRepo.findByNroDocumento(nroDocSalida);
        boolean todasEmpacadas = lineas.stream().allMatch(l -> {
            BigDecimal empacado = detallePackingRepo.findByNroDocSalidaAndNroLinea(nroDocSalida, l.getNroLinea())
                    .stream().map(DetallePacking::getCantidadEmpacada)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            return empacado.compareTo(l.getCantidadPickeada()) >= 0;
        });
        if (todasEmpacadas) {
            docSalidaRepo.findById(nroDocSalida).ifPresent(doc -> {
                doc.setCodEstado("EM");
                docSalidaRepo.save(doc);
            });
        }
    }

    // ─── Despacho ──────────────────────────────────────────────────────────────

    @Transactional
    public DocumentoSalida liberarParaDespacho(String nroDocSalida, String nroGuia,
                                                Integer codTransportista, String patenteVehiculo) {
        DocumentoSalida doc = docSalidaRepo.findById(nroDocSalida)
                .orElseThrow(() -> WmsException.notFound("Documento", nroDocSalida));
        if (!"EM".equals(doc.getCodEstado()))
            throw WmsException.conflict("El documento debe estar en estado 'EM' (Empacado). Estado actual: " + doc.getCodEstado());
        if (nroGuia == null || nroGuia.isBlank())
            throw WmsException.unprocessable("Debe indicar un número de guía", "nroGuia");

        doc.setNroGuia(nroGuia);
        doc.setCodTransportista(codTransportista);
        doc.setPatenteVehiculo(patenteVehiculo);
        doc.setCodEstado("ED");
        return docSalidaRepo.save(doc);
    }

    @Transactional
    public DocumentoSalida confirmarDespacho(String nroDocSalida) {
        DocumentoSalida doc = docSalidaRepo.findById(nroDocSalida)
                .orElseThrow(() -> WmsException.notFound("Documento", nroDocSalida));
        if (!"ED".equals(doc.getCodEstado()))
            throw WmsException.conflict("El documento debe estar en estado 'ED' (En Despacho). Estado actual: " + doc.getCodEstado());

        doc.setCodEstado("DE");
        doc.setFechaDespacho(Instant.now());
        docSalidaRepo.save(doc);

        bultoRepo.findByNroDocSalidaOrderByFechaCreacionDesc(nroDocSalida).forEach(b -> {
            b.setCodEstado("D");
            bultoRepo.save(b);
        });
        return doc;
    }

    /**
     * Despacho parcial: despacha solo los bultos indicados.
     * Si quedan bultos en estado C (cerrados, no despachados aún), el documento
     * permanece en ED. Cuando todos los bultos están despachados (D), el documento
     * pasa a DE (Despachado).
     */
    @Transactional
    public DocumentoSalida confirmarDespachoParcial(String nroDocSalida, List<Long> idBultos) {
        DocumentoSalida doc = docSalidaRepo.findById(nroDocSalida)
                .orElseThrow(() -> WmsException.notFound("Documento", nroDocSalida));
        if (!"ED".equals(doc.getCodEstado()))
            throw WmsException.conflict("El documento debe estar en estado 'ED'. Estado actual: " + doc.getCodEstado());
        if (idBultos == null || idBultos.isEmpty())
            throw WmsException.conflict("Debe seleccionar al menos un bulto para despachar");

        for (Long idBulto : idBultos) {
            Bulto bulto = bultoRepo.findById(idBulto)
                    .orElseThrow(() -> WmsException.notFound("Bulto", String.valueOf(idBulto)));
            if (!nroDocSalida.equals(bulto.getNroDocSalida()))
                throw WmsException.conflict("El bulto " + bulto.getCodBulto() + " no pertenece a este documento");
            if (!"C".equals(bulto.getCodEstado()))
                throw WmsException.conflict("El bulto " + bulto.getCodBulto() + " no está cerrado (estado: " + bulto.getCodEstado() + ")");
            bulto.setCodEstado("D");
            bultoRepo.save(bulto);
        }

        // Si todos los bultos del documento están despachados → cerrar documento
        List<Bulto> todosBultos = bultoRepo.findByNroDocSalidaOrderByFechaCreacionDesc(nroDocSalida);
        boolean todosDepachados = todosBultos.stream().allMatch(b -> "D".equals(b.getCodEstado()));
        if (todosDepachados) {
            doc.setCodEstado("DE");
            doc.setFechaDespacho(Instant.now());
        }
        return docSalidaRepo.save(doc);
    }

    @Transactional
    public DocumentoSalida anularDespacho(String nroDocSalida) {
        DocumentoSalida doc = docSalidaRepo.findById(nroDocSalida)
                .orElseThrow(() -> WmsException.notFound("Documento", nroDocSalida));
        if (!List.of("ED","DE").contains(doc.getCodEstado()))
            throw WmsException.conflict("Solo se puede anular en estado ED o DE. Estado actual: " + doc.getCodEstado());

        doc.setCodEstado("EM");
        doc.setNroGuia(null);
        doc.setFechaDespacho(null);
        doc.setCodTransportista(null);
        doc.setPatenteVehiculo(null);
        docSalidaRepo.save(doc);

        bultoRepo.findByNroDocSalidaOrderByFechaCreacionDesc(nroDocSalida).forEach(b -> {
            if ("D".equals(b.getCodEstado())) {
                b.setCodEstado("C");
                bultoRepo.save(b);
            }
        });
        return doc;
    }
}

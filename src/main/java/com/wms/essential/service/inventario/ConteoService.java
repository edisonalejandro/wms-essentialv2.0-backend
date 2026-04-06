package com.wms.essential.service.inventario;

import com.wms.essential.domain.InventarioAlmacen;
import com.wms.essential.domain.TomaDetalle;
import com.wms.essential.domain.TomaInventario;
import com.wms.essential.exception.WmsException;
import com.wms.essential.repository.InventarioAlmacenRepository;
import com.wms.essential.repository.TomaDetalleRepository;
import com.wms.essential.repository.TomaInventarioRepository;
import com.wms.essential.util.MovimientoHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ConteoService {

    private final TomaInventarioRepository tomaRepo;
    private final TomaDetalleRepository    tomaDetalleRepo;
    private final InventarioAlmacenRepository inventarioRepo;
    private final AjusteService            ajusteService;

    // ─── Tomas ─────────────────────────────────────────────────────────────────

    public Page<TomaInventario> listar(String codAlmacen, String estado, Pageable pageable) {
        Specification<TomaInventario> spec = (root, q, cb) -> {
            var preds = new java.util.ArrayList<jakarta.persistence.criteria.Predicate>();
            preds.add(cb.equal(root.get("codAlmacen"), codAlmacen));
            if (estado != null && !estado.isBlank())
                preds.add(cb.equal(root.get("codEstado"), estado));
            return cb.and(preds.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };
        return tomaRepo.findAll(spec, pageable);
    }

    @Transactional
    public TomaInventario crear(String codAlmacen, String descripcion, String codUsuario) {
        TomaInventario toma = TomaInventario.builder()
                .codAlmacen(codAlmacen)
                .descripcion(descripcion)
                .codUsuario(codUsuario)
                .codEstado("AB")
                .build();
        return tomaRepo.save(toma);
    }

    /** Agrega filas de ubicación+producto al conteo tomando el stock actual como cantidad_sistema */
    @Transactional
    public List<TomaDetalle> agregarUbicacion(Long idToma, String codUbicacion) {
        TomaInventario toma = tomaRepo.findById(idToma)
                .orElseThrow(() -> WmsException.notFound("Toma", String.valueOf(idToma)));
        if (!"AB".equals(toma.getCodEstado()))
            throw WmsException.conflict("La toma debe estar en estado AB para agregar ubicaciones");

        List<InventarioAlmacen> stock = inventarioRepo
                .findByCodAlmacenAndCodUbicacion(toma.getCodAlmacen(), codUbicacion);

        if (stock.isEmpty()) {
            // Agrega fila vacía para contar desde cero
            TomaDetalle d = TomaDetalle.builder()
                    .idToma(idToma)
                    .codAlmacen(toma.getCodAlmacen())
                    .codUbicacion(codUbicacion)
                    .codProducto("VACIO")
                    .cantidadSistema(BigDecimal.ZERO)
                    .build();
            return List.of(tomaDetalleRepo.save(d));
        }

        return stock.stream().map(inv -> {
            TomaDetalle d = TomaDetalle.builder()
                    .idToma(idToma)
                    .codAlmacen(toma.getCodAlmacen())
                    .codUbicacion(codUbicacion)
                    .codProducto(inv.getCodProducto())
                    .codLpn(inv.getCodLpn())
                    .cantidadSistema(inv.getCantidadDisponible())
                    .build();
            return tomaDetalleRepo.save(d);
        }).toList();
    }

    public TomaInventario obtener(Long idToma) {
        return tomaRepo.findById(idToma)
                .orElseThrow(() -> WmsException.notFound("Toma", String.valueOf(idToma)));
    }

    public List<TomaDetalle> listarDetalle(Long idToma) {
        return tomaDetalleRepo.findByIdToma(idToma);
    }

    public List<TomaDetalle> diferencias(Long idToma) {
        return tomaDetalleRepo.findDiferencias(idToma);
    }

    /** Registra el conteo de una línea (usado desde RF o ADM) */
    @Transactional
    public TomaDetalle registrarConteo(Long idTomaDetalle, BigDecimal cantidadContada, String codUsuario) {
        TomaDetalle det = tomaDetalleRepo.findById(idTomaDetalle)
                .orElseThrow(() -> WmsException.notFound("TomaDetalle", String.valueOf(idTomaDetalle)));
        TomaInventario toma = tomaRepo.findById(det.getIdToma())
                .orElseThrow(() -> WmsException.notFound("Toma", String.valueOf(det.getIdToma())));

        if (!"AB".equals(toma.getCodEstado()) && !"EP".equals(toma.getCodEstado()))
            throw WmsException.conflict("La toma no está en proceso");

        det.setCantidadContada(cantidadContada);
        det.setCodUsuarioConteo(codUsuario);
        det.setFechaConteo(Instant.now());

        // Primera vez que se registra conteo: pasar toma a EP
        if ("AB".equals(toma.getCodEstado())) {
            toma.setCodEstado("EP");
            tomaRepo.save(toma);
        }

        return tomaDetalleRepo.save(det);
    }

    /** Aplica ajustes de inventario para todas las líneas con diferencia no ajustadas */
    @Transactional
    public Map<String, Object> aplicarAjustes(Long idToma, String codUsuario) {
        TomaInventario toma = tomaRepo.findById(idToma)
                .orElseThrow(() -> WmsException.notFound("Toma", String.valueOf(idToma)));

        List<TomaDetalle> pendientes = tomaDetalleRepo.findByIdTomaAndAjustadoFalse(idToma)
                .stream().filter(d -> d.getCantidadContada() != null
                        && d.getCantidadContada().compareTo(d.getCantidadSistema()) != 0)
                .toList();

        int ajustados = 0;
        for (TomaDetalle det : pendientes) {
            ajusteService.ajustar(
                    det.getCodAlmacen(), det.getCodUbicacion(), det.getCodProducto(),
                    det.getCodLpn(), det.getCantidadContada(), codUsuario, "Conteo Cíclico Toma#" + idToma
            );
            det.setAjustado(true);
            tomaDetalleRepo.save(det);
            ajustados++;
        }

        // Cerrar toma si todos los ítems están contados
        long sinContar = tomaDetalleRepo.countByIdTomaAndCantidadContadaIsNull(idToma);
        if (sinContar == 0) {
            toma.setCodEstado("CE");
            toma.setFechaCierre(Instant.now());
            tomaRepo.save(toma);
        }

        return Map.of("ajustados", ajustados, "sinContar", sinContar,
                "estado", toma.getCodEstado());
    }

    @Transactional
    public TomaInventario anular(Long idToma) {
        TomaInventario toma = tomaRepo.findById(idToma)
                .orElseThrow(() -> WmsException.notFound("Toma", String.valueOf(idToma)));
        if ("CE".equals(toma.getCodEstado()))
            throw WmsException.conflict("No se puede anular una toma ya cerrada");
        toma.setCodEstado("AN");
        return tomaRepo.save(toma);
    }
}

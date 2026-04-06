package com.wms.essential.service.inventario;

import com.wms.essential.domain.*;
import com.wms.essential.exception.WmsException;
import com.wms.essential.repository.*;
import com.wms.essential.util.MovimientoHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReposicionService {

    private final TareaReposicionRepository tareaRepo;
    private final InventarioAlmacenRepository inventarioRepo;
    private final StockMinimoRepository stockMinimoRepo;
    private final UbicacionFisicaRepository ubicacionRepo;
    private final MovimientoHelper movimientoHelper;

    public List<TareaReposicion> listarPendientes(String codAlmacen) {
        return tareaRepo.findByCodAlmacenAndCodEstadoOrderByFechaCreacionAsc(codAlmacen, "PE");
    }

    public List<TareaReposicion> listarTodas(String codAlmacen) {
        return tareaRepo.findByCodAlmacenOrderByFechaCreacionDesc(codAlmacen);
    }

    /**
     * Analiza todas las ubicaciones de picking (PP/SM) del almacén y genera
     * tareas de reposición para aquellas con stock por debajo del mínimo configurado.
     * No genera tarea duplicada si ya existe una pendiente para el mismo slot.
     */
    @Transactional
    public List<TareaReposicion> detectarYGenerarTareas(String codAlmacen, String codUsuario) {
        List<StockMinimo> minimos = stockMinimoRepo.findByCodAlmacen(codAlmacen);
        List<TareaReposicion> generadas = new ArrayList<>();

        for (StockMinimo sm : minimos) {
            if (sm.getCantidadMinima().compareTo(BigDecimal.ZERO) <= 0) continue;

            // Buscar slots de picking con stock de este producto
            List<InventarioAlmacen> slots = inventarioRepo.findStockPickingSlots(codAlmacen, sm.getCodProducto());

            for (InventarioAlmacen slot : slots) {
                BigDecimal stockSlot = slot.getCantidadDisponible().add(slot.getCantidadReservada());
                if (stockSlot.compareTo(sm.getCantidadMinima()) >= 0) continue;

                // Ya existe tarea pendiente para este slot → no duplicar
                boolean yaTiene = tareaRepo.existsByCodAlmacenAndCodProductoAndCodUbicacionDestinoAndCodEstadoIn(
                        codAlmacen, sm.getCodProducto(), slot.getCodUbicacion(), List.of("PE", "AS"));
                if (yaTiene) continue;

                // Hay stock bulk disponible para reponer?
                List<InventarioAlmacen> bulkDisp = inventarioRepo.findStockBulkFefo(codAlmacen, sm.getCodProducto());
                if (bulkDisp.isEmpty()) continue;

                // Calcular cuánto reponer: preferir llegar al óptimo, si no, llegar al mínimo
                BigDecimal objetivo = sm.getCantidadOptima() != null ? sm.getCantidadOptima() : sm.getCantidadMinima();
                BigDecimal necesario = objetivo.subtract(stockSlot).max(BigDecimal.ZERO);
                if (necesario.compareTo(BigDecimal.ZERO) <= 0) continue;

                // Limitar a lo disponible en bulk
                BigDecimal bulkTotal = bulkDisp.stream()
                        .map(InventarioAlmacen::getCantidadDisponible)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal cantSolicitar = necesario.min(bulkTotal);

                // Sugerir la mejor ubicación bulk de origen (FEFO)
                InventarioAlmacen mejorBulk = bulkDisp.get(0);

                long seq = tareaRepo.count() + 1 + generadas.size();
                String nroTarea = "REP-" + String.format("%07d", seq);

                TareaReposicion tarea = TareaReposicion.builder()
                        .nroTarea(nroTarea)
                        .codAlmacen(codAlmacen)
                        .codProducto(sm.getCodProducto())
                        .codUbicacionDestino(slot.getCodUbicacion())
                        .codUbicacionOrigen(mejorBulk.getCodUbicacion())
                        .codLpnOrigen(mejorBulk.getCodLpn())
                        .cantidadSolicitada(cantSolicitar)
                        .cantidadRepuesta(BigDecimal.ZERO)
                        .codEstado("PE")
                        .codUsuarioGenera(codUsuario)
                        .build();

                tareaRepo.save(tarea);
                generadas.add(tarea);
            }
        }
        return generadas;
    }

    /**
     * RF: operador confirma la ejecución física de la reposición.
     * Mueve stock de ubicación origen → destino y registra movimiento 304.
     */
    @Transactional
    public TareaReposicion confirmarReposicion(String nroTarea,
                                               String codUbicacionOrigen,
                                               String codLpnOrigen,
                                               BigDecimal cantidadRepuesta,
                                               String codUsuario) {
        TareaReposicion tarea = tareaRepo.findByNroTarea(nroTarea)
                .orElseThrow(() -> WmsException.notFound("TareaReposicion", nroTarea));

        if (!"PE".equals(tarea.getCodEstado()) && !"AS".equals(tarea.getCodEstado()))
            throw WmsException.conflict("La tarea ya fue completada o anulada (estado: " + tarea.getCodEstado() + ")");

        if (cantidadRepuesta == null || cantidadRepuesta.compareTo(BigDecimal.ZERO) <= 0)
            throw WmsException.unprocessable("La cantidad repuesta debe ser mayor a cero", "cantidadRepuesta");

        if (cantidadRepuesta.compareTo(tarea.getCantidadSolicitada()) > 0)
            throw WmsException.unprocessable(
                "La cantidad repuesta (" + cantidadRepuesta + ") supera la solicitada (" + tarea.getCantidadSolicitada() + ")",
                "cantidadRepuesta");

        String origen = codUbicacionOrigen != null ? codUbicacionOrigen : tarea.getCodUbicacionOrigen();
        String lpnOrigen = codLpnOrigen != null ? codLpnOrigen : tarea.getCodLpnOrigen();

        if (origen == null)
            throw WmsException.unprocessable("Debe indicar la ubicación de origen", "codUbicacionOrigen");

        // Descontar de origen
        InventarioAlmacen invOrigen = inventarioRepo
                .findByUbicacionProductoLpn(tarea.getCodAlmacen(), origen, tarea.getCodProducto(), lpnOrigen)
                .orElseThrow(() -> WmsException.unprocessable(
                        "No hay stock de " + tarea.getCodProducto() + " en " + origen, "codUbicacionOrigen"));

        if (invOrigen.getCantidadDisponible().compareTo(cantidadRepuesta) < 0)
            throw WmsException.unprocessable(
                "Stock insuficiente en origen: disponible=" + invOrigen.getCantidadDisponible(), "cantidadRepuesta");

        invOrigen.setCantidadDisponible(invOrigen.getCantidadDisponible().subtract(cantidadRepuesta));
        inventarioRepo.save(invOrigen);

        // Agregar al destino (slot de picking)
        InventarioAlmacen invDestino = inventarioRepo
                .findByUbicacionProductoLpn(tarea.getCodAlmacen(), tarea.getCodUbicacionDestino(), tarea.getCodProducto(), null)
                .orElseGet(() -> InventarioAlmacen.builder()
                        .codAlmacen(tarea.getCodAlmacen())
                        .codUbicacion(tarea.getCodUbicacionDestino())
                        .codProducto(tarea.getCodProducto())
                        .lote(invOrigen.getLote())
                        .fechaVencimiento(invOrigen.getFechaVencimiento())
                        .cantidadDisponible(BigDecimal.ZERO)
                        .cantidadReservada(BigDecimal.ZERO)
                        .codEstado("D")
                        .build());

        invDestino.setCantidadDisponible(invDestino.getCantidadDisponible().add(cantidadRepuesta));
        inventarioRepo.save(invDestino);

        // Movimiento tipo 304 = Reposición
        movimientoHelper.registrar(304, tarea.getCodAlmacen(), codUsuario,
                origen, tarea.getCodUbicacionDestino(), tarea.getCodProducto(), lpnOrigen,
                nroTarea, null, cantidadRepuesta, null, null, null);

        tarea.setCodUbicacionOrigen(origen);
        tarea.setCodLpnOrigen(lpnOrigen);
        tarea.setCantidadRepuesta(cantidadRepuesta);
        tarea.setCodEstado("RC");
        tarea.setCodUsuarioEjecuta(codUsuario);
        tarea.setFechaEjecucion(Instant.now());

        return tareaRepo.save(tarea);
    }

    @Transactional
    public TareaReposicion anular(String nroTarea) {
        TareaReposicion tarea = tareaRepo.findByNroTarea(nroTarea)
                .orElseThrow(() -> WmsException.notFound("TareaReposicion", nroTarea));

        if ("RC".equals(tarea.getCodEstado()))
            throw WmsException.conflict("No se puede anular una tarea ya completada");
        if ("AN".equals(tarea.getCodEstado()))
            throw WmsException.conflict("La tarea ya está anulada");

        tarea.setCodEstado("AN");
        return tareaRepo.save(tarea);
    }

    /** Conteo de tareas pendientes — para el dashboard. */
    public long contarPendientes(String codAlmacen) {
        return tareaRepo.countByCodAlmacenAndCodEstado(codAlmacen, "PE");
    }
}

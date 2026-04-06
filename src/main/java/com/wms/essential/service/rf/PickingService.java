package com.wms.essential.service.rf;

import com.wms.essential.domain.*;
import com.wms.essential.exception.WmsException;
import com.wms.essential.repository.*;
import com.wms.essential.service.opcionales.NotificacionService;
import com.wms.essential.service.opcionales.SeriesService;
import com.wms.essential.util.MovimientoHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PickingService {

    private final DocumentoSalidaRepository documentoSalidaRepo;
    private final DetalleSalidaRepository detalleSalidaRepo;
    private final DetallePickingRepository detallePickingRepo;
    private final InventarioAlmacenRepository inventarioRepo;
    private final MovimientoHelper movimientoHelper;
    private final SeriesService seriesService;
    private final NotificacionService notificacionService;

    public List<DocumentoSalida> listarPendientes(String codAlmacen) {
        return documentoSalidaRepo.findByCodAlmacenAndCodEstadoIn(codAlmacen, List.of("P", "EP"));
    }

    @Transactional
    public DetallePicking obtenerSiguienteTarea(String nroDocumento, String codAlmacen) {
        DetallePicking dp = detallePickingRepo
                .findFirstByNroDocumentoAndCodAlmacenAndCodEstadoOrderByIdPickingAsc(nroDocumento, codAlmacen, "P")
                .orElse(null);
        // Marca inicio cuando el operador recibe la tarea por primera vez
        if (dp != null && dp.getFechaInicio() == null) {
            dp.setFechaInicio(LocalDateTime.now());
            detallePickingRepo.save(dp);
        }
        return dp;
    }

    @Transactional
    public void confirmarPicking(Long idPicking, String codAlmacen, String codUsuario,
                                  BigDecimal cantidadPickeada, String nroSerie) {

        DetallePicking dp = detallePickingRepo.findById(idPicking)
                .orElseThrow(() -> WmsException.notFound("DetallePicking", String.valueOf(idPicking)));

        if (cantidadPickeada.compareTo(dp.getCantidadSolicitada()) > 0)
            throw WmsException.conflict("Cantidad a pickear supera lo solicitado");

        InventarioAlmacen inv = inventarioRepo
                .findByUbicacionProductoLpn(codAlmacen, dp.getCodUbicacion(), dp.getCodProducto(), dp.getCodLpn())
                .orElseThrow(() -> WmsException.conflict("Sin stock reservado en ubicación " + dp.getCodUbicacion()));

        // Stock fue reservado al liberar el pedido: consumir de cantidadReservada
        if (inv.getCantidadReservada().compareTo(cantidadPickeada) < 0)
            throw WmsException.conflict("Cantidad excede la reserva en ubicación " + dp.getCodUbicacion());

        inv.setCantidadReservada(inv.getCantidadReservada().subtract(cantidadPickeada));
        if (inv.getCantidadReservada().compareTo(BigDecimal.ZERO) <= 0
                && inv.getCantidadDisponible().compareTo(BigDecimal.ZERO) <= 0)
            inventarioRepo.delete(inv);
        else
            inventarioRepo.save(inv);

        dp.setCantidadPickeada(dp.getCantidadPickeada().add(cantidadPickeada));
        dp.setCodUsuario(codUsuario);
        if (dp.getCantidadPickeada().compareTo(dp.getCantidadSolicitada()) >= 0) {
            dp.setCodEstado("C");
            dp.setFechaFin(LocalDateTime.now());
        } else {
            dp.setCodEstado("E");
        }
        detallePickingRepo.save(dp);

        // 600 = Picking Pedido
        movimientoHelper.registrar(600, codAlmacen, codUsuario,
                dp.getCodUbicacion(), null, dp.getCodProducto(), dp.getCodLpn(),
                dp.getNroDocumento(), dp.getNroLinea(), cantidadPickeada, null, null, null);

        // Registrar egreso de serie si aplica
        if (nroSerie != null && !nroSerie.isBlank()) {
            seriesService.despachar(nroSerie.trim(), codAlmacen, dp.getNroDocumento());
        }

        actualizarEstadoDocumento(dp.getNroDocumento(), codAlmacen);
    }

    private void actualizarEstadoDocumento(String nroDocumento, String codAlmacen) {
        DocumentoSalida doc = documentoSalidaRepo.findById(nroDocumento)
                .orElseThrow(() -> WmsException.notFound("DocumentoSalida", nroDocumento));
        List<DetallePicking> detalles = detallePickingRepo.findByNroDocumentoAndCodAlmacen(nroDocumento, codAlmacen);
        boolean todoCompleto = detalles.stream().allMatch(d -> "C".equals(d.getCodEstado()));
        doc.setCodEstado(todoCompleto ? "PK" : "EP");
        documentoSalidaRepo.save(doc);

        // Notificar cuando el picking del pedido queda completo
        if (todoCompleto) {
            notificacionService.crearPedidoListoDespacho(codAlmacen, nroDocumento);
        }
    }
}

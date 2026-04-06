package com.wms.essential.service.rf;

import com.wms.essential.domain.*;
import com.wms.essential.domain.DetalleEntradaId;
import com.wms.essential.exception.WmsException;
import com.wms.essential.repository.*;
import com.wms.essential.service.opcionales.NotificacionService;
import com.wms.essential.service.opcionales.SeriesService;
import com.wms.essential.util.MovimientoHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RecepcionService {

    private final DocumentoEntradaRepository documentoEntradaRepo;
    private final DetalleEntradaRepository detalleEntradaRepo;
    private final InventarioAlmacenRepository inventarioRepo;
    private final LpnRepository lpnRepo;
    private final UbicacionFisicaRepository ubicacionRepo;
    private final MovimientoHelper movimientoHelper;
    private final SeriesService seriesService;
    private final NotificacionService notificacionService;

    /** Estado PE=Pendiente, ER=En Recepcion */
    public List<DocumentoEntrada> listarPendientes(String codAlmacen) {
        return documentoEntradaRepo.findByCodAlmacenAndCodEstadoIn(codAlmacen, List.of("PE", "ER"));
    }

    public List<DetalleEntrada> obtenerDetalles(String nroDocumento) {
        return detalleEntradaRepo.findByNroDocumento(nroDocumento);
    }

    /**
     * Recibe una línea de un documento de entrada.
     * Si no se escanea LPN, se auto-genera uno con formato LPN-{almacen}-{timestamp}.
     * Si el producto controla serie, se registran los números de serie recibidos.
     * Retorna el codLpn efectivamente usado (escaneado o auto-generado).
     */
    @Transactional
    public String recibirLinea(String nroDocumento, String nroLinea, String codAlmacen,
                              String codUsuario, BigDecimal cantidadRecibida,
                              String codLpn, String lote, LocalDate fechaVencimiento,
                              List<String> series) {

        DetalleEntrada detalle = detalleEntradaRepo
                .findByNroDocumentoAndNroLinea(nroDocumento, nroLinea)
                .orElseThrow(() -> WmsException.notFound("DetalleEntrada", nroDocumento + "/" + nroLinea));

        DocumentoEntrada doc = documentoEntradaRepo.findById(nroDocumento)
                .orElseThrow(() -> WmsException.notFound("DocumentoEntrada", nroDocumento));

        UbicacionFisica ubicRec = ubicacionRepo
                .findByCodAlmacenAndTipoUbicacionAndCodEstado(codAlmacen, "R", "A")
                .stream().findFirst()
                .orElseThrow(() -> WmsException.conflict("No hay ubicación de Recepción disponible"));

        // Auto-generar LPN si no viene escaneado — garantiza trazabilidad
        if (codLpn == null || codLpn.isBlank()) {
            codLpn = "LPN-" + codAlmacen.toUpperCase() + "-" + Instant.now().toEpochMilli();
        }

        // Crear o recuperar el LPN en la ubicación de recepción
        final String lpnFinal = codLpn;
        Lpn lpn = lpnRepo.findByCodLpnAndCodAlmacen(lpnFinal, codAlmacen)
                .orElse(Lpn.builder()
                        .codLpn(lpnFinal)
                        .codAlmacen(codAlmacen)
                        .codUbicacion(ubicRec.getCodUbicacion())
                        .codEstado("D")
                        .build());
        lpnRepo.save(lpn);

        InventarioAlmacen inv = inventarioRepo
                .findByUbicacionProductoLpn(codAlmacen, ubicRec.getCodUbicacion(), detalle.getCodProducto(), lpnFinal)
                .orElse(InventarioAlmacen.builder()
                        .codAlmacen(codAlmacen)
                        .codUbicacion(ubicRec.getCodUbicacion())
                        .codProducto(detalle.getCodProducto())
                        .codLpn(lpnFinal)
                        .cantidadDisponible(BigDecimal.ZERO)
                        .codEstado("D")
                        .build());

        // Propagar lote y fecha de vencimiento al inventario para FEFO
        if (lote != null && !lote.isBlank()) inv.setLote(lote);
        if (fechaVencimiento != null)        inv.setFechaVencimiento(fechaVencimiento);
        inv.setCantidadDisponible(inv.getCantidadDisponible().add(cantidadRecibida));
        inventarioRepo.save(inv);

        if (lote != null) detalle.setLote(lote);
        if (fechaVencimiento != null) detalle.setFechaVencimiento(fechaVencimiento);
        detalle.setCantidadRecibida(detalle.getCantidadRecibida().add(cantidadRecibida));
        if (detalle.getCantidadRecibida().compareTo(detalle.getCantidadSolicitada()) >= 0)
            detalle.setCodEstado("RC");
        else
            detalle.setCodEstado("ER");
        detalleEntradaRepo.save(detalle);

        // 100 = Ingreso Compra
        movimientoHelper.registrar(100, codAlmacen, codUsuario,
                ubicRec.getCodUbicacion(), null, detalle.getCodProducto(), lpnFinal,
                nroDocumento, nroLinea, cantidadRecibida, null, null, null);

        // Registrar series si el producto las controla
        if (series != null && !series.isEmpty()) {
            for (String nroSerie : series) {
                if (nroSerie != null && !nroSerie.isBlank()) {
                    seriesService.ingresar(codAlmacen, detalle.getCodProducto(), nroSerie.trim(),
                            ubicRec.getCodUbicacion(), lpnFinal, nroDocumento, null, codUsuario);
                }
            }
        }

        // Actualizar estado del documento
        List<DetalleEntrada> detalles = detalleEntradaRepo.findByNroDocumento(nroDocumento);
        boolean todoCompleto = detalles.stream().allMatch(d -> "RC".equals(d.getCodEstado()));
        boolean algunoEnProceso = detalles.stream().anyMatch(d -> "ER".equals(d.getCodEstado()) || "RC".equals(d.getCodEstado()));
        if (todoCompleto) doc.setCodEstado("RC");
        else if (algunoEnProceso) doc.setCodEstado("ER");
        documentoEntradaRepo.save(doc);

        // Notificar cuando la OC queda completamente recibida
        if (todoCompleto) {
            notificacionService.crearRecepcionCompleta(codAlmacen, nroDocumento);
        }

        return lpnFinal;
    }
}

package com.wms.essential.service.salidas;

import com.wms.essential.domain.*;
import com.wms.essential.exception.WmsException;
import com.wms.essential.repository.*;
import com.wms.essential.util.MovimientoHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * A5 — Cross-Docking.
 * Asigna mercadería recién recibida directamente a un pedido pendiente,
 * saltando el almacenamiento. Genera movimientos 100 (entrada) + 600 (picking)
 * en la misma transacción.
 */
@Service
@RequiredArgsConstructor
public class CrossDockService {

    private final DetalleSalidaRepository detalleSalidaRepo;
    private final DocumentoSalidaRepository docSalidaRepo;
    private final DetallePickingRepository detallePickingRepo;
    private final InventarioAlmacenRepository inventarioRepo;
    private final CrossDockRepository crossDockRepo;
    private final MovimientoHelper movimientoHelper;

    // ── DTOs ──────────────────────────────────────────────────────────────

    public record OportunidadCrossDock(
            String nroDocSalida,
            String nroLinea,
            String codProducto,
            String codCliente,
            String tipoDocumento,
            BigDecimal cantidadSolicitada,
            BigDecimal cantidadPickeada,
            BigDecimal cantidadPendiente
    ) {}

    public record EjecutarCrossDockRequest(
            String nroDocEntrada,
            String nroLineaEntrada,
            String nroDocSalida,
            String nroLineaSalida,
            String codAlmacen,
            String codProducto,
            BigDecimal cantidad,
            String codUbicacion,
            String codLpn,
            String lote,
            String codUsuario
    ) {}

    // ── Detección ─────────────────────────────────────────────────────────

    /**
     * Detecta pedidos en PE/LI que necesitan el producto recién recibido.
     */
    public List<OportunidadCrossDock> detectarOportunidades(
            String codAlmacen, String codProducto, BigDecimal cantidadDisponible) {

        return detalleSalidaRepo
                .findOportunidadesCrossDock(codAlmacen, codProducto)
                .stream()
                .map(d -> {
                    BigDecimal pendiente = d.getCantidadSolicitada()
                            .subtract(d.getCantidadPickeada());
                    BigDecimal aAsignar = pendiente.min(cantidadDisponible);
                    DocumentoSalida doc = docSalidaRepo.findById(d.getNroDocumento())
                            .orElse(null);
                    return new OportunidadCrossDock(
                            d.getNroDocumento(),
                            d.getNroLinea(),
                            d.getCodProducto(),
                            doc != null ? doc.getCodCliente() : null,
                            doc != null ? doc.getTipoDocumento() : null,
                            d.getCantidadSolicitada(),
                            d.getCantidadPickeada(),
                            aAsignar
                    );
                })
                .filter(o -> o.cantidadPendiente().compareTo(BigDecimal.ZERO) > 0)
                .toList();
    }

    // ── Ejecución ─────────────────────────────────────────────────────────

    /**
     * Ejecuta el cross-dock:
     * 1. Reserva el stock recién creado (disponible → reservada)
     * 2. Crea tarea de picking apuntando a la ubicación de recepción
     * 3. Actualiza cantidadPickeada en DetalleSalida
     * 4. Registra movimiento 600 (picking salida)
     * 5. Avanza estado del DocumentoSalida si corresponde
     * 6. Guarda registro de auditoría CrossDock
     */
    @Transactional
    public void ejecutarCrossDock(EjecutarCrossDockRequest req) {

        // Validar DetalleSalida
        DetalleSalida detSalida = detalleSalidaRepo
                .findByNroDocumentoAndNroLinea(req.nroDocSalida(), req.nroLineaSalida())
                .orElseThrow(() -> WmsException.notFound("DetalleSalida",
                        req.nroDocSalida() + "/" + req.nroLineaSalida()));

        if (!"PE".equals(detSalida.getCodEstado()))
            throw WmsException.conflict("La línea de salida ya fue pickeada o no está pendiente");

        BigDecimal pendiente = detSalida.getCantidadSolicitada()
                .subtract(detSalida.getCantidadPickeada());
        if (req.cantidad().compareTo(pendiente) > 0)
            throw WmsException.conflict("Cantidad cross-dock (" + req.cantidad()
                    + ") supera lo pendiente (" + pendiente + ")");

        // Reservar stock en ubicación de recepción (disponible → reservada)
        // Si codUbicacion no viene, resolverlo por LPN+producto
        InventarioAlmacen inv;
        if (req.codUbicacion() != null && !req.codUbicacion().isBlank()) {
            inv = inventarioRepo
                    .findByUbicacionProductoLpn(req.codAlmacen(), req.codUbicacion(),
                            req.codProducto(), req.codLpn())
                    .orElseThrow(() -> WmsException.conflict(
                            "Sin stock en ubicación " + req.codUbicacion() + " para cross-dock"));
        } else {
            inv = inventarioRepo
                    .findFirstByCodAlmacenAndCodLpnAndCodProducto(
                            req.codAlmacen(), req.codLpn(), req.codProducto())
                    .orElseThrow(() -> WmsException.conflict(
                            "Sin stock para LPN " + req.codLpn() + " y producto " + req.codProducto()));
        }

        if (inv.getCantidadDisponible().compareTo(req.cantidad()) < 0)
            throw WmsException.conflict("Stock insuficiente para cross-dock: disponible="
                    + inv.getCantidadDisponible() + ", solicitado=" + req.cantidad());

        inv.setCantidadDisponible(inv.getCantidadDisponible().subtract(req.cantidad()));
        inv.setCantidadReservada(inv.getCantidadReservada().add(req.cantidad()));
        inventarioRepo.save(inv);

        // Crear tarea de picking en la zona de recepción (operator va a buscar ahí)
        detallePickingRepo.save(DetallePicking.builder()
                .nroDocumento(req.nroDocSalida())
                .nroLinea(req.nroLineaSalida())
                .codAlmacen(req.codAlmacen())
                .codProducto(req.codProducto())
                .codUbicacion(inv.getCodUbicacion())     // ubicación real donde quedó el stock
                .codLpn(req.codLpn())
                .lote(req.lote())
                .cantidadSolicitada(req.cantidad())
                .cantidadPickeada(req.cantidad()) // marcado directamente como pickeado
                .codEstado("C")                  // Completo — el mismo acto de CD es el picking
                .codUsuario(req.codUsuario())
                .build());

        // Consumir la reserva inmediatamente (cross-dock = picking instantáneo)
        inv.setCantidadReservada(inv.getCantidadReservada().subtract(req.cantidad()));
        if (inv.getCantidadDisponible().compareTo(BigDecimal.ZERO) <= 0
                && inv.getCantidadReservada().compareTo(BigDecimal.ZERO) <= 0)
            inventarioRepo.delete(inv);
        else
            inventarioRepo.save(inv);

        // Actualizar DetalleSalida
        detSalida.setCantidadPickeada(detSalida.getCantidadPickeada().add(req.cantidad()));
        if (detSalida.getCantidadPickeada().compareTo(detSalida.getCantidadSolicitada()) >= 0)
            detSalida.setCodEstado("PK");
        detalleSalidaRepo.save(detSalida);

        // 600 = Picking Pedido (salida por cross-dock)
        movimientoHelper.registrar(600, req.codAlmacen(), req.codUsuario(),
                inv.getCodUbicacion(), null, req.codProducto(), req.codLpn(),
                req.nroDocSalida(), req.nroLineaSalida(), req.cantidad(), null, null, null);

        // Avanzar estado DocumentoSalida
        actualizarEstadoDocumento(req.nroDocSalida(), req.codAlmacen());

        // Auditoría
        crossDockRepo.save(CrossDock.builder()
                .nroDocEntrada(req.nroDocEntrada())
                .nroLineaEnt(req.nroLineaEntrada())
                .nroDocSalida(req.nroDocSalida())
                .nroLineaSal(req.nroLineaSalida())
                .codAlmacen(req.codAlmacen())
                .codProducto(req.codProducto())
                .cantidad(req.cantidad())
                .codUbicacion(inv.getCodUbicacion())
                .codLpn(req.codLpn())
                .lote(req.lote())
                .codUsuario(req.codUsuario())
                .build());
    }

    // ── Historial ─────────────────────────────────────────────────────────

    public List<CrossDock> historial(String codAlmacen) {
        return crossDockRepo.findByCodAlmacenOrderByFechaOperacionDesc(codAlmacen);
    }

    // ── Privado ───────────────────────────────────────────────────────────

    private void actualizarEstadoDocumento(String nroDocumento, String codAlmacen) {
        DocumentoSalida doc = docSalidaRepo.findById(nroDocumento).orElse(null);
        if (doc == null) return;

        List<DetalleSalida> lineas = detalleSalidaRepo.findByNroDocumento(nroDocumento);
        boolean todasPickeadas = lineas.stream().allMatch(d -> "PK".equals(d.getCodEstado()));
        boolean algunaPickeada = lineas.stream().anyMatch(d -> "PK".equals(d.getCodEstado()));

        if (todasPickeadas)
            doc.setCodEstado("PC");       // Picking Completo
        else if (algunaPickeada)
            doc.setCodEstado("EP");       // En Picking
        else if ("PE".equals(doc.getCodEstado()) || "LI".equals(doc.getCodEstado()))
            doc.setCodEstado("EP");

        docSalidaRepo.save(doc);
    }
}

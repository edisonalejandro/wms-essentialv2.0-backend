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
import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class PedidoADMService {

    private final DocumentoSalidaRepository docRepo;
    private final DetalleSalidaRepository detalleRepo;
    private final InventarioAlmacenRepository inventarioRepo;
    private final DetallePickingRepository detallePickingRepo;

    // ── Consultas ──

    public Page<DocumentoSalida> buscar(String codAlmacen, String estado,
                                         String codCliente, LocalDate desde,
                                         LocalDate hasta, Pageable pageable) {
        Specification<DocumentoSalida> spec = (root, query, cb) -> {
            List<Predicate> ps = new ArrayList<>();
            ps.add(cb.equal(root.get("codAlmacen"), codAlmacen));
            if (estado != null && !estado.isBlank())
                ps.add(cb.equal(root.get("codEstado"), estado));
            if (codCliente != null && !codCliente.isBlank())
                ps.add(cb.equal(root.get("codCliente"), codCliente));
            if (desde != null)
                ps.add(cb.greaterThanOrEqualTo(root.get("fechaEmision"), desde));
            if (hasta != null)
                ps.add(cb.lessThanOrEqualTo(root.get("fechaEmision"), hasta));
            return cb.and(ps.toArray(new Predicate[0]));
        };
        return docRepo.findAll(spec, pageable);
    }

    public DocumentoSalida obtener(String nroDocumento) {
        return docRepo.findById(nroDocumento)
                .orElseThrow(() -> WmsException.notFound("DocumentoSalida", nroDocumento));
    }

    public List<DetalleSalida> obtenerDetalles(String nroDocumento) {
        obtener(nroDocumento);
        return detalleRepo.findByNroDocumento(nroDocumento);
    }

    // ── Escritura cabecera ──

    @Transactional
    public DocumentoSalida crear(String nroDocumento, String codAlmacen, String tipoDocumento,
                                  String codCliente, LocalDate fechaEmision,
                                  String observaciones, String codUsuario) {
        if (docRepo.existsById(nroDocumento))
            throw WmsException.conflict("Ya existe un pedido con número: " + nroDocumento);

        DocumentoSalida doc = DocumentoSalida.builder()
                .nroDocumento(nroDocumento)
                .codAlmacen(codAlmacen)
                .tipoDocumento(tipoDocumento != null ? tipoDocumento : "NO")
                .codCliente(codCliente)
                .fechaEmision(fechaEmision != null ? fechaEmision : LocalDate.now())
                .codEstado("PE")
                .codUsuario(codUsuario)
                .observaciones(observaciones)
                .fechaCreacion(Instant.now())
                .build();
        return docRepo.save(doc);
    }

    @Transactional
    public DocumentoSalida actualizar(String nroDocumento, String codCliente,
                                       LocalDate fechaEmision, String observaciones) {
        DocumentoSalida doc = obtener(nroDocumento);
        if ("ED".equals(doc.getCodEstado()) || "DE".equals(doc.getCodEstado()) || "CE".equals(doc.getCodEstado()))
            throw WmsException.conflict("No se puede modificar pedido en estado " + doc.getCodEstado());

        if (codCliente != null) doc.setCodCliente(codCliente);
        if (fechaEmision != null) doc.setFechaEmision(fechaEmision);
        if (observaciones != null) doc.setObservaciones(observaciones);
        return docRepo.save(doc);
    }

    @Transactional
    public void anular(String nroDocumento) {
        DocumentoSalida doc = obtener(nroDocumento);
        if ("ED".equals(doc.getCodEstado()) || "DE".equals(doc.getCodEstado()))
            throw WmsException.conflict("No se puede anular un pedido en estado " + doc.getCodEstado());

        // Liberar reservas de stock para tareas de picking pendientes
        List<DetallePicking> tareasPendientes = detallePickingRepo
                .findByNroDocumentoAndCodAlmacen(nroDocumento, doc.getCodAlmacen())
                .stream().filter(dp -> "P".equals(dp.getCodEstado()) || "E".equals(dp.getCodEstado()))
                .toList();

        for (DetallePicking dp : tareasPendientes) {
            BigDecimal pendiente = dp.getCantidadSolicitada().subtract(dp.getCantidadPickeada());
            if (pendiente.compareTo(BigDecimal.ZERO) > 0) {
                inventarioRepo.findByUbicacionProductoLpn(
                        doc.getCodAlmacen(), dp.getCodUbicacion(), dp.getCodProducto(), dp.getCodLpn())
                    .ifPresent(inv -> {
                        inv.setCantidadReservada(inv.getCantidadReservada().subtract(pendiente).max(BigDecimal.ZERO));
                        inv.setCantidadDisponible(inv.getCantidadDisponible().add(pendiente));
                        inventarioRepo.save(inv);
                    });
            }
            detallePickingRepo.delete(dp);
        }

        doc.setCodEstado("CE");
        docRepo.save(doc);
    }

    // ── Escritura líneas ──

    @Transactional
    public DetalleSalida agregarLinea(String nroDocumento, String codProducto,
                                       BigDecimal cantidadSolicitada, String observaciones) {
        DocumentoSalida doc = obtener(nroDocumento);
        if ("EP".equals(doc.getCodEstado()) || "PC".equals(doc.getCodEstado())
                || "EE".equals(doc.getCodEstado()) || "ED".equals(doc.getCodEstado())
                || "DE".equals(doc.getCodEstado()) || "CE".equals(doc.getCodEstado()))
            throw WmsException.conflict("No se pueden agregar líneas al pedido en estado " + doc.getCodEstado());

        long total = detalleRepo.countByNroDocumento(nroDocumento);
        String nroLinea = String.format("%04d", total + 1);

        DetalleSalida d = DetalleSalida.builder()
                .nroDocumento(nroDocumento)
                .nroLinea(nroLinea)
                .codProducto(codProducto)
                .cantidadSolicitada(cantidadSolicitada)
                .cantidadPickeada(BigDecimal.ZERO)
                .cantidadDespachada(BigDecimal.ZERO)
                .codEstado("PE")
                .observaciones(observaciones)
                .build();

        if ("PE".equals(doc.getCodEstado())) {
            doc.setCodEstado("LI");
            docRepo.save(doc);
        }
        return detalleRepo.save(d);
    }

    @Transactional
    public DetalleSalida actualizarLinea(String nroDocumento, String nroLinea,
                                          BigDecimal cantidadSolicitada, String observaciones) {
        DetalleSalida d = detalleRepo.findByNroDocumentoAndNroLinea(nroDocumento, nroLinea)
                .orElseThrow(() -> WmsException.notFound("DetalleSalida", nroDocumento + "/" + nroLinea));
        if ("PK".equals(d.getCodEstado()) || "EP".equals(d.getCodEstado()))
            throw WmsException.conflict("No se puede modificar una línea ya en picking");

        if (cantidadSolicitada != null) d.setCantidadSolicitada(cantidadSolicitada);
        if (observaciones != null) d.setObservaciones(observaciones);
        return detalleRepo.save(d);
    }

    @Transactional
    public void eliminarLinea(String nroDocumento, String nroLinea) {
        DetalleSalida d = detalleRepo.findByNroDocumentoAndNroLinea(nroDocumento, nroLinea)
                .orElseThrow(() -> WmsException.notFound("DetalleSalida", nroDocumento + "/" + nroLinea));
        if (!"PE".equals(d.getCodEstado()))
            throw WmsException.conflict("No se puede eliminar una línea en estado " + d.getCodEstado());
        detalleRepo.deleteByNroDocumentoAndNroLinea(nroDocumento, nroLinea);
    }

    @Transactional
    public void cancelarLinea(String nroDocumento, String nroLinea) {
        DocumentoSalida doc = obtener(nroDocumento);
        if ("ED".equals(doc.getCodEstado()) || "DE".equals(doc.getCodEstado()) || "CE".equals(doc.getCodEstado()))
            throw WmsException.conflict("No se puede cancelar una línea de un pedido en estado " + doc.getCodEstado());

        DetalleSalida linea = detalleRepo.findByNroDocumentoAndNroLinea(nroDocumento, nroLinea)
                .orElseThrow(() -> WmsException.notFound("DetalleSalida", nroDocumento + "/" + nroLinea));

        if ("CA".equals(linea.getCodEstado()))
            throw WmsException.conflict("La línea ya está cancelada");
        if ("EP".equals(linea.getCodEstado()) || "DE".equals(linea.getCodEstado()))
            throw WmsException.conflict("No se puede cancelar una línea ya despachada");

        // Liberar stock reservado de las tareas de picking pendientes para esta línea
        List<DetallePicking> tareasPendientes = detallePickingRepo
                .findByNroDocumentoAndCodAlmacen(nroDocumento, doc.getCodAlmacen())
                .stream()
                .filter(dp -> nroLinea.equals(dp.getNroLinea())
                        && ("P".equals(dp.getCodEstado()) || "E".equals(dp.getCodEstado())))
                .toList();

        for (DetallePicking dp : tareasPendientes) {
            BigDecimal pendiente = dp.getCantidadSolicitada().subtract(dp.getCantidadPickeada());
            if (pendiente.compareTo(BigDecimal.ZERO) > 0) {
                inventarioRepo.findByUbicacionProductoLpn(
                        doc.getCodAlmacen(), dp.getCodUbicacion(), dp.getCodProducto(), dp.getCodLpn())
                    .ifPresent(inv -> {
                        inv.setCantidadReservada(inv.getCantidadReservada().subtract(pendiente).max(BigDecimal.ZERO));
                        inv.setCantidadDisponible(inv.getCantidadDisponible().add(pendiente));
                        inventarioRepo.save(inv);
                    });
            }
            detallePickingRepo.delete(dp);
        }

        linea.setCodEstado("CA");
        detalleRepo.save(linea);

        // Recalcular estado del documento según líneas restantes
        List<DetalleSalida> todasLineas = detalleRepo.findByNroDocumento(nroDocumento);
        boolean todasCanceladas = todasLineas.stream().allMatch(l -> "CA".equals(l.getCodEstado()));
        boolean todasTerminadas = todasLineas.stream().allMatch(l ->
                "CA".equals(l.getCodEstado()) || "PK".equals(l.getCodEstado()) || "DE".equals(l.getCodEstado()));
        boolean hayEnPicking = todasLineas.stream().anyMatch(l ->
                "PE".equals(l.getCodEstado()) || "E".equals(l.getCodEstado()));

        if (todasCanceladas) {
            doc.setCodEstado("CE");
        } else if (todasTerminadas) {
            doc.setCodEstado("PK");
        } else if (hayEnPicking) {
            doc.setCodEstado("EP");
        }
        docRepo.save(doc);
    }

    // ── Liberar para picking ──

    @Transactional
    public DocumentoSalida liberarParaPicking(String nroDocumento) {
        DocumentoSalida doc = obtener(nroDocumento);
        if (!"LI".equals(doc.getCodEstado()) && !"PE".equals(doc.getCodEstado()))
            throw WmsException.conflict("Solo se pueden liberar pedidos en estado PE o LI");

        List<DetalleSalida> lineas = detalleRepo.findByNroDocumento(nroDocumento);
        if (lineas.isEmpty())
            throw WmsException.conflict("El pedido no tiene líneas");

        // Validar stock total antes de reservar (falla todo o nada)
        for (DetalleSalida linea : lineas) {
            BigDecimal disponible = inventarioRepo.sumStockDisponible(doc.getCodAlmacen(), linea.getCodProducto());
            if (disponible.compareTo(linea.getCantidadSolicitada()) < 0)
                throw WmsException.conflict(
                    "Stock insuficiente para " + linea.getCodProducto()
                    + ": disponible=" + disponible + ", solicitado=" + linea.getCantidadSolicitada());
        }

        // Reservar stock FIFO y crear tareas DetallePicking por cada línea
        for (DetalleSalida linea : lineas) {
            BigDecimal pendiente = linea.getCantidadSolicitada();

            List<InventarioAlmacen> stocks = inventarioRepo
                .findStockFefo(doc.getCodAlmacen(), linea.getCodProducto());

            for (InventarioAlmacen inv : stocks) {
                if (pendiente.compareTo(BigDecimal.ZERO) <= 0) break;

                BigDecimal aReservar = inv.getCantidadDisponible().min(pendiente);

                // Mover de disponible a reservada
                inv.setCantidadDisponible(inv.getCantidadDisponible().subtract(aReservar));
                inv.setCantidadReservada(inv.getCantidadReservada().add(aReservar));
                inventarioRepo.save(inv);

                // Crear tarea de picking apuntando a esta ubicación/LPN, propagando lote (FEFO)
                long seq = detallePickingRepo.countByNroDocumento(nroDocumento) + 1;
                detallePickingRepo.save(DetallePicking.builder()
                    .nroDocumento(nroDocumento)
                    .nroLinea(linea.getNroLinea())
                    .codAlmacen(doc.getCodAlmacen())
                    .codProducto(linea.getCodProducto())
                    .codUbicacion(inv.getCodUbicacion())
                    .codLpn(inv.getCodLpn())
                    .lote(inv.getLote())
                    .cantidadSolicitada(aReservar)
                    .build());

                pendiente = pendiente.subtract(aReservar);
            }
        }

        doc.setCodEstado("EP");
        return docRepo.save(doc);
    }
}

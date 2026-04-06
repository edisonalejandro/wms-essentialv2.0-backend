package com.wms.essential.service.opcionales;

import com.wms.essential.domain.DevolucionCliente;
import com.wms.essential.domain.InventarioAlmacen;
import com.wms.essential.exception.WmsException;
import com.wms.essential.repository.DevolucionClienteRepository;
import com.wms.essential.repository.InventarioAlmacenRepository;
import com.wms.essential.util.MovimientoHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DevolucionClienteService {

    private final DevolucionClienteRepository repo;
    private final InventarioAlmacenRepository inventarioRepo;
    private final MovimientoHelper movimientoHelper;

    public Page<DevolucionCliente> listar(String codAlmacen, Pageable pageable) {
        return repo.findByCodAlmacenOrderByFechaCreacionDesc(codAlmacen, pageable);
    }

    public List<DevolucionCliente> listarPendientes(String codAlmacen) {
        return repo.findByCodAlmacenAndCodEstadoOrderByFechaCreacionDesc(codAlmacen, "PE");
    }

    /**
     * ADM registra la devolución esperada: qué producto debe devolver el cliente,
     * con referencia al documento de salida original.
     */
    @Transactional
    public DevolucionCliente registrar(String nroDocSalida, String codAlmacen,
                                       String codProducto, String lote,
                                       BigDecimal cantidadEsperada, String motivo,
                                       String observaciones, String codUsuario) {

        if (cantidadEsperada == null || cantidadEsperada.compareTo(BigDecimal.ZERO) <= 0)
            throw WmsException.unprocessable("La cantidad esperada debe ser mayor a cero", "cantidadEsperada");

        long seq = repo.count() + 1;
        String nroDev = "RMA-" + String.format("%07d", seq);
        while (repo.existsByNroDevolucion(nroDev)) {
            seq++;
            nroDev = "RMA-" + String.format("%07d", seq);
        }

        DevolucionCliente dev = DevolucionCliente.builder()
                .nroDevolucion(nroDev)
                .nroDocSalida(nroDocSalida)
                .codAlmacen(codAlmacen)
                .codProducto(codProducto)
                .lote(lote)
                .cantidadEsperada(cantidadEsperada)
                .cantidadBuena(BigDecimal.ZERO)
                .cantidadDanada(BigDecimal.ZERO)
                .cantidadDestruir(BigDecimal.ZERO)
                .motivo(motivo)
                .observaciones(observaciones)
                .codEstado("PE")
                .codUsuarioRegistro(codUsuario)
                .build();

        return repo.save(dev);
    }

    /**
     * RF/ADM confirma la recepción física: inspecciona y clasifica la mercadería.
     * - cantidadBuena → ingresa al stock de la ubicación destino normal
     * - cantidadDanada → ingresa al stock de la ubicación cuarentena
     * - cantidadDestruir → se registra como baja (sin stock)
     */
    @Transactional
    public DevolucionCliente recibirInspeccion(String nroDevolucion,
                                               BigDecimal cantidadBuena,
                                               BigDecimal cantidadDanada,
                                               BigDecimal cantidadDestruir,
                                               String codUbicacionDestino,
                                               String codUbicacionCuarentena,
                                               String observaciones,
                                               String codUsuario) {

        DevolucionCliente dev = repo.findByNroDevolucion(nroDevolucion)
                .orElseThrow(() -> WmsException.notFound("DevolucionCliente", nroDevolucion));

        if (!"PE".equals(dev.getCodEstado()))
            throw WmsException.conflict("La devolución ya fue procesada (estado: " + dev.getCodEstado() + ")");

        BigDecimal totalInspeccionado = cantidadBuena.add(cantidadDanada).add(cantidadDestruir);
        if (totalInspeccionado.compareTo(BigDecimal.ZERO) <= 0)
            throw WmsException.unprocessable("Debe ingresar al menos una unidad inspeccionada", "cantidadBuena");

        if (totalInspeccionado.compareTo(dev.getCantidadEsperada()) > 0)
            throw WmsException.unprocessable(
                "La cantidad inspeccionada (" + totalInspeccionado + ") supera la esperada (" + dev.getCantidadEsperada() + ")",
                "cantidadBuena");

        // Ingreso a stock de mercadería BUENA
        if (cantidadBuena.compareTo(BigDecimal.ZERO) > 0) {
            if (codUbicacionDestino == null || codUbicacionDestino.isBlank())
                throw WmsException.unprocessable("Debe indicar la ubicación destino para la mercadería buena", "codUbicacionDestino");

            agregarAlInventario(dev.getCodAlmacen(), codUbicacionDestino,
                    dev.getCodProducto(), dev.getLote(), cantidadBuena);

            movimientoHelper.registrar(701, dev.getCodAlmacen(), codUsuario,
                    codUbicacionDestino, null, dev.getCodProducto(), null,
                    nroDevolucion, null, cantidadBuena, null, null, null);
        }

        // Ingreso a cuarentena de mercadería DAÑADA
        if (cantidadDanada.compareTo(BigDecimal.ZERO) > 0) {
            if (codUbicacionCuarentena == null || codUbicacionCuarentena.isBlank())
                throw WmsException.unprocessable("Debe indicar la ubicación de cuarentena para la mercadería dañada", "codUbicacionCuarentena");

            agregarAlInventario(dev.getCodAlmacen(), codUbicacionCuarentena,
                    dev.getCodProducto(), dev.getLote(), cantidadDanada);

            movimientoHelper.registrar(701, dev.getCodAlmacen(), codUsuario,
                    codUbicacionCuarentena, null, dev.getCodProducto(), null,
                    nroDevolucion, null, cantidadDanada, null, null, null);
        }

        // cantidadDestruir → solo se registra el movimiento, no genera stock
        if (cantidadDestruir.compareTo(BigDecimal.ZERO) > 0) {
            movimientoHelper.registrar(702, dev.getCodAlmacen(), codUsuario,
                    null, null, dev.getCodProducto(), null,
                    nroDevolucion, null, cantidadDestruir, null, null, null);
        }

        dev.setCantidadBuena(cantidadBuena);
        dev.setCantidadDanada(cantidadDanada);
        dev.setCantidadDestruir(cantidadDestruir);
        dev.setCodUbicacionDestino(codUbicacionDestino);
        dev.setCodUbicacionCuarentena(codUbicacionCuarentena);
        dev.setObservaciones(observaciones != null ? observaciones : dev.getObservaciones());
        dev.setCodEstado("RC");
        dev.setCodUsuarioRecepcion(codUsuario);
        dev.setFechaRecepcion(Instant.now());

        return repo.save(dev);
    }

    @Transactional
    public DevolucionCliente anular(String nroDevolucion) {
        DevolucionCliente dev = repo.findByNroDevolucion(nroDevolucion)
                .orElseThrow(() -> WmsException.notFound("DevolucionCliente", nroDevolucion));

        if ("AN".equals(dev.getCodEstado()))
            throw WmsException.conflict("La devolución ya está anulada");
        if ("RC".equals(dev.getCodEstado()))
            throw WmsException.conflict("No se puede anular una devolución ya recibida. Realice un ajuste manual de inventario.");

        dev.setCodEstado("AN");
        return repo.save(dev);
    }

    private void agregarAlInventario(String codAlmacen, String codUbicacion,
                                     String codProducto, String lote, BigDecimal cantidad) {
        InventarioAlmacen inv = inventarioRepo
                .findByUbicacionProductoLpn(codAlmacen, codUbicacion, codProducto, null)
                .orElseGet(() -> InventarioAlmacen.builder()
                        .codAlmacen(codAlmacen)
                        .codUbicacion(codUbicacion)
                        .codProducto(codProducto)
                        .lote(lote)
                        .cantidadDisponible(BigDecimal.ZERO)
                        .cantidadReservada(BigDecimal.ZERO)
                        .codEstado("D")
                        .build());

        inv.setCantidadDisponible(inv.getCantidadDisponible().add(cantidad));
        if (lote != null && inv.getLote() == null) inv.setLote(lote);
        inventarioRepo.save(inv);
    }
}

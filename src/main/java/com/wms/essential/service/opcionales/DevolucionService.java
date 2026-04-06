package com.wms.essential.service.opcionales;

import com.wms.essential.domain.DevolucionRecepcion;
import com.wms.essential.domain.DocumentoEntrada;
import com.wms.essential.domain.InventarioAlmacen;
import com.wms.essential.exception.WmsException;
import com.wms.essential.repository.DevolucionRecepcionRepository;
import com.wms.essential.repository.DocumentoEntradaRepository;
import com.wms.essential.repository.InventarioAlmacenRepository;
import com.wms.essential.util.MovimientoHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DevolucionService {

    private final DevolucionRecepcionRepository devolucionRepo;
    private final DocumentoEntradaRepository docEntradaRepo;
    private final InventarioAlmacenRepository inventarioRepo;
    private final MovimientoHelper movimientoHelper;

    public Page<DevolucionRecepcion> listar(String codAlmacen, Pageable pageable) {
        return devolucionRepo.findByCodAlmacenOrderByFechaCreacionDesc(codAlmacen, pageable);
    }

    public List<DevolucionRecepcion> listarPorDocumento(String nroDocumento) {
        return devolucionRepo.findByNroDocumentoRcOrderByFechaCreacionDesc(nroDocumento);
    }

    @Transactional
    public DevolucionRecepcion registrar(String nroDocumentoRc, String codAlmacen,
                                         String codProducto, String codUbicacion,
                                         BigDecimal cantidad, String motivo,
                                         String observaciones, String codUsuario) {

        // Validar que el documento existe y está recibido
        DocumentoEntrada doc = docEntradaRepo.findByNroDocumento(nroDocumentoRc)
                .orElseThrow(() -> WmsException.notFound("DocumentoEntrada", nroDocumentoRc));

        if (!"RC".equals(doc.getCodEstado())) {
            throw WmsException.unprocessable("El documento no está en estado Recibido (RC)", "nroDocumentoRc");
        }

        // Validar stock disponible en la ubicación
        String ubi = codUbicacion != null ? codUbicacion : "";
        InventarioAlmacen inv = inventarioRepo
                .findByUbicacionProductoLpn(codAlmacen, ubi, codProducto, "")
                .orElseThrow(() -> WmsException.unprocessable("No hay stock disponible para devolver en esta ubicación", "codProducto"));

        if (inv.getCantidadDisponible().compareTo(cantidad) < 0) {
            throw WmsException.unprocessable("Stock insuficiente: disponible=" + inv.getCantidadDisponible(), "cantidad");
        }

        // Descontar stock
        inv.setCantidadDisponible(inv.getCantidadDisponible().subtract(cantidad));
        inventarioRepo.save(inv);

        // Número correlativo
        long count = devolucionRepo.count() + 1;
        String nroDev = "DEV-" + String.format("%07d", count);

        DevolucionRecepcion dev = DevolucionRecepcion.builder()
                .nroDevolucion(nroDev)
                .nroDocumentoRc(nroDocumentoRc)
                .codAlmacen(codAlmacen)
                .codProducto(codProducto)
                .codUbicacion(codUbicacion)
                .cantidad(cantidad)
                .motivo(motivo)
                .observaciones(observaciones)
                .codUsuario(codUsuario)
                .codEstado("P")
                .fechaDevolucion(LocalDate.now())
                .build();

        devolucionRepo.save(dev);

        // Transacción tipo 900 = DEVOLUCION A PROVEEDOR
        movimientoHelper.registrar(900, codAlmacen, codUsuario,
                codUbicacion, null, codProducto, null,
                nroDev, null, cantidad, null, null, null);

        return dev;
    }

    @Transactional
    public DevolucionRecepcion anular(String nroDevolucion) {
        DevolucionRecepcion dev = devolucionRepo.findByNroDevolucion(nroDevolucion)
                .orElseThrow(() -> WmsException.notFound("DevolucionRecepcion", nroDevolucion));

        if ("A".equals(dev.getCodEstado())) {
            throw WmsException.conflict("La devolución ya está anulada");
        }

        // Reintegrar stock
        String ubi = dev.getCodUbicacion() != null ? dev.getCodUbicacion() : "";
        InventarioAlmacen inv = inventarioRepo
                .findByUbicacionProductoLpn(dev.getCodAlmacen(), ubi, dev.getCodProducto(), "")
                .orElse(null);

        if (inv != null) {
            inv.setCantidadDisponible(inv.getCantidadDisponible().add(dev.getCantidad()));
            inventarioRepo.save(inv);
        }

        dev.setCodEstado("A");
        return devolucionRepo.save(dev);
    }
}

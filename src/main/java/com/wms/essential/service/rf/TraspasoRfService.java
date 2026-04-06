package com.wms.essential.service.rf;

import com.wms.essential.domain.InventarioAlmacen;
import com.wms.essential.domain.Lpn;
import com.wms.essential.exception.WmsException;
import com.wms.essential.repository.InventarioAlmacenRepository;
import com.wms.essential.repository.LpnRepository;
import com.wms.essential.util.MovimientoHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TraspasoRfService {

    private final InventarioAlmacenRepository inventarioRepo;
    private final LpnRepository lpnRepo;
    private final MovimientoHelper movimientoHelper;

    /** Consulta el contenido del LPN origen para mostrar al operador. */
    public List<InventarioAlmacen> consultarLpn(String codAlmacen, String codLpn) {
        List<InventarioAlmacen> stock = inventarioRepo.findByCodAlmacenAndCodLpn(codAlmacen, codLpn);
        if (stock.isEmpty()) {
            throw WmsException.notFound("LPN", codLpn);
        }
        return stock;
    }

    /**
     * Traspasa todo el inventario del LPN origen al LPN destino.
     * Ambos LPN deben pertenecer al mismo almacén.
     * Si el LPN destino no existe, se crea en la misma ubicación del origen.
     * Registra movimiento tipo 303 (Consolidación LPN / Traspaso Intra-Almacén).
     */
    @Transactional
    public void traspasar(String codAlmacen, String codLpnOrigen, String codLpnDestino, String codUsuario) {

        if (codLpnOrigen.equalsIgnoreCase(codLpnDestino)) {
            throw WmsException.conflict("El LPN origen y destino no pueden ser el mismo");
        }

        Lpn lpnOrigen = lpnRepo.findByCodLpnAndCodAlmacen(codLpnOrigen, codAlmacen)
                .orElseThrow(() -> WmsException.notFound("LPN origen", codLpnOrigen));

        List<InventarioAlmacen> stocks = inventarioRepo.findByCodAlmacenAndCodLpn(codAlmacen, codLpnOrigen);
        if (stocks.isEmpty()) {
            throw WmsException.conflict("El LPN origen no tiene inventario para traspasar");
        }

        // LPN destino: existe o se crea en la misma ubicación del origen
        Lpn lpnDestino = lpnRepo.findByCodLpnAndCodAlmacen(codLpnDestino, codAlmacen)
                .orElseGet(() -> {
                    Lpn nuevo = Lpn.builder()
                            .codLpn(codLpnDestino)
                            .codAlmacen(codAlmacen)
                            .codUbicacion(lpnOrigen.getCodUbicacion())
                            .codEstado("A")
                            .build();
                    return lpnRepo.save(nuevo);
                });

        String ubicacion = lpnOrigen.getCodUbicacion();

        for (InventarioAlmacen inv : stocks) {
            BigDecimal cantidad = inv.getCantidadDisponible();

            // Eliminar stock del LPN origen
            inventarioRepo.delete(inv);

            // Agregar al LPN destino (misma ubicación)
            InventarioAlmacen invDestino = inventarioRepo
                    .findByUbicacionProductoLpn(codAlmacen, lpnDestino.getCodUbicacion(),
                            inv.getCodProducto(), codLpnDestino)
                    .orElse(InventarioAlmacen.builder()
                            .codAlmacen(codAlmacen)
                            .codUbicacion(lpnDestino.getCodUbicacion())
                            .codProducto(inv.getCodProducto())
                            .codLpn(codLpnDestino)
                            .cantidadDisponible(BigDecimal.ZERO)
                            .codEstado("D")
                            .build());
            invDestino.setCantidadDisponible(invDestino.getCantidadDisponible().add(cantidad));
            inventarioRepo.save(invDestino);

            // 303 = Consolidación LPN (Traspaso Intra-Almacén)
            movimientoHelper.registrar(303, codAlmacen, codUsuario,
                    ubicacion, lpnDestino.getCodUbicacion(),
                    inv.getCodProducto(), codLpnDestino,
                    null, null, cantidad, null, null, null);
        }

        // Marcar LPN origen como vacío (sin ubicación activa)
        lpnOrigen.setCodEstado("V"); // Vacío
        lpnOrigen.setCodUbicacion(null);
        lpnRepo.save(lpnOrigen);
    }
}

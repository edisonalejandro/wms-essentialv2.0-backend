package com.wms.essential.service.rf;

import com.wms.essential.domain.InventarioAlmacen;
import com.wms.essential.domain.Lpn;
import com.wms.essential.domain.UbicacionFisica;
import com.wms.essential.exception.WmsException;
import com.wms.essential.repository.InventarioAlmacenRepository;
import com.wms.essential.repository.LpnRepository;
import com.wms.essential.repository.UbicacionFisicaRepository;
import com.wms.essential.service.mantenedores.UbicacionService;
import com.wms.essential.util.MovimientoHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReubicacionService {

    private final InventarioAlmacenRepository inventarioRepo;
    private final LpnRepository lpnRepo;
    private final UbicacionFisicaRepository ubicacionRepo;
    private final UbicacionService ubicacionService;
    private final MovimientoHelper movimientoHelper;

    /** Obtiene el contenido actual de un LPN para mostrar al operador. */
    public List<InventarioAlmacen> consultarLpn(String codAlmacen, String codLpn) {
        List<InventarioAlmacen> stock = inventarioRepo.findByCodAlmacenAndCodLpn(codAlmacen, codLpn);
        if (stock.isEmpty()) {
            throw WmsException.notFound("LPN", codLpn);
        }
        return stock;
    }

    /**
     * Mueve todo el inventario del LPN de su ubicación actual a la ubicación destino.
     * Registra un movimiento tipo 302 (Reubicación) por cada línea de producto.
     */
    @Transactional
    public void reubicarLpn(String codAlmacen, String codLpn,
                             String codUbicacionDestino, String codUsuario) {

        Lpn lpn = lpnRepo.findByCodLpnAndCodAlmacen(codLpn, codAlmacen)
                .orElseThrow(() -> WmsException.notFound("LPN", codLpn));

        UbicacionFisica destino = ubicacionRepo.findByCodUbicacionAndCodAlmacen(codUbicacionDestino, codAlmacen)
                .orElseThrow(() -> WmsException.notFound("Ubicación destino", codUbicacionDestino));

        String ubicacionOrigen = lpn.getCodUbicacion();
        if (ubicacionOrigen == null) {
            throw WmsException.conflict("El LPN no tiene ubicación origen asignada");
        }
        if (ubicacionOrigen.equalsIgnoreCase(codUbicacionDestino)) {
            throw WmsException.conflict("La ubicación destino es igual a la ubicación actual del LPN");
        }

        List<InventarioAlmacen> stocks = inventarioRepo.findByCodAlmacenAndCodLpn(codAlmacen, codLpn);
        if (stocks.isEmpty()) {
            throw WmsException.conflict("El LPN no tiene inventario para reubicar");
        }

        // Validar capacidad del destino antes de mover
        BigDecimal totalLpn = stocks.stream()
                .map(InventarioAlmacen::getCantidadDisponible)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        ubicacionService.validarCapacidad(codAlmacen, codUbicacionDestino, totalLpn);

        for (InventarioAlmacen inv : stocks) {
            // Restar de ubicación origen
            InventarioAlmacen invOrigen = inventarioRepo
                    .findByUbicacionProductoLpn(codAlmacen, ubicacionOrigen, inv.getCodProducto(), codLpn)
                    .orElseThrow(() -> WmsException.conflict("Inconsistencia de inventario en LPN"));

            BigDecimal cantMover = inv.getCantidadDisponible();
            invOrigen.setCantidadDisponible(invOrigen.getCantidadDisponible().subtract(cantMover));
            if (invOrigen.getCantidadDisponible().compareTo(BigDecimal.ZERO) <= 0) {
                inventarioRepo.delete(invOrigen);
            } else {
                inventarioRepo.save(invOrigen);
            }

            // Sumar en ubicación destino
            InventarioAlmacen invDestino = inventarioRepo
                    .findByUbicacionProductoLpn(codAlmacen, codUbicacionDestino, inv.getCodProducto(), codLpn)
                    .orElse(InventarioAlmacen.builder()
                            .codAlmacen(codAlmacen)
                            .codUbicacion(codUbicacionDestino)
                            .codProducto(inv.getCodProducto())
                            .codLpn(codLpn)
                            .cantidadDisponible(BigDecimal.ZERO)
                            .codEstado("D")
                            .build());
            invDestino.setCantidadDisponible(invDestino.getCantidadDisponible().add(cantMover));
            inventarioRepo.save(invDestino);

            // 302 = Reubicación LPN
            movimientoHelper.registrar(302, codAlmacen, codUsuario,
                    ubicacionOrigen, codUbicacionDestino, inv.getCodProducto(), codLpn,
                    null, null, cantMover, null, null, null);
        }

        // Actualizar ubicación en la entidad LPN
        lpn.setCodUbicacion(codUbicacionDestino);
        lpnRepo.save(lpn);
    }
}

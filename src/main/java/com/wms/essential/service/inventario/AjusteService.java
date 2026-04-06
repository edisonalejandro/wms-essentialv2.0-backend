package com.wms.essential.service.inventario;

import com.wms.essential.domain.InventarioAlmacen;
import com.wms.essential.exception.WmsException;
import com.wms.essential.repository.InventarioAlmacenRepository;
import com.wms.essential.util.MovimientoHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class AjusteService {

    private final InventarioAlmacenRepository inventarioRepo;
    private final MovimientoHelper movimientoHelper;

    @Transactional
    public void ajustar(String codAlmacen, String codUbicacion, String codProducto,
                        String codLpn, BigDecimal cantidadNueva,
                        String codUsuario, String motivo) {

        InventarioAlmacen inv = inventarioRepo
                .findByUbicacionProductoLpn(codAlmacen, codUbicacion, codProducto, codLpn)
                .orElse(null);

        BigDecimal cantidadAnterior = inv != null ? inv.getCantidadDisponible() : BigDecimal.ZERO;
        BigDecimal diferencia = cantidadNueva.subtract(cantidadAnterior);

        if (diferencia.compareTo(BigDecimal.ZERO) == 0) return;

        if (cantidadNueva.compareTo(BigDecimal.ZERO) <= 0) {
            if (inv != null) inventarioRepo.delete(inv);
        } else {
            if (inv == null) {
                inv = InventarioAlmacen.builder()
                        .codAlmacen(codAlmacen)
                        .codUbicacion(codUbicacion)
                        .codProducto(codProducto)
                        .codLpn(codLpn)
                        .cantidadDisponible(cantidadNueva)
                        .codEstado("D")
                        .build();
            } else {
                inv.setCantidadDisponible(cantidadNueva);
            }
            inventarioRepo.save(inv);
        }

        // Registrar movimiento (400 = Ajuste)
        movimientoHelper.registrar(400, codAlmacen, codUsuario,
                codUbicacion, null, codProducto, codLpn,
                null, null, diferencia, cantidadAnterior, null, null);
    }
}

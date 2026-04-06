package com.wms.essential.service.rf;

import com.wms.essential.domain.*;
import com.wms.essential.exception.WmsException;
import com.wms.essential.repository.*;
import com.wms.essential.service.mantenedores.UbicacionService;
import com.wms.essential.util.MovimientoHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AlmacenamientoService {

    private final InventarioAlmacenRepository inventarioRepo;
    private final LpnRepository lpnRepo;
    private final UbicacionFisicaRepository ubicacionRepo;
    private final TareaRepository tareaRepo;
    private final UbicacionService ubicacionService;
    private final MovimientoHelper movimientoHelper;

    public List<Tarea> obtenerTareasPendientes(String codAlmacen, String codUsuario) {
        // Tareas de almacenamiento (tipo 301 = Almacenamiento LPN) asignadas al usuario o sin asignar
        return tareaRepo.findAll().stream()
                .filter(t -> codAlmacen.equals(t.getCodAlmacen()))
                .filter(t -> "N".equals(t.getCodEstado()))
                .filter(t -> t.getCodUsuario() == null || codUsuario.equals(t.getCodUsuario()))
                .toList();
    }

    @Transactional
    public void almacenarLpn(String codAlmacen, String codLpn, String codUbicacionDestino,
                              String codUsuario, Long idTarea) {

        Lpn lpn = lpnRepo.findByCodLpnAndCodAlmacen(codLpn, codAlmacen)
                .orElseThrow(() -> WmsException.notFound("LPN", codLpn));

        UbicacionFisica destino = ubicacionRepo.findByCodUbicacionAndCodAlmacen(codUbicacionDestino, codAlmacen)
                .orElseThrow(() -> WmsException.notFound("Ubicación", codUbicacionDestino));

        String ubicacionOrigen = lpn.getCodUbicacion();

        // Calcular el total de unidades del LPN a trasladar y validar capacidad destino
        List<InventarioAlmacen> stocks = inventarioRepo.findByCodAlmacenAndCodLpn(codAlmacen, codLpn);
        BigDecimal totalLpn = stocks.stream()
                .map(InventarioAlmacen::getCantidadDisponible)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        ubicacionService.validarCapacidad(codAlmacen, codUbicacionDestino, totalLpn);
        for (InventarioAlmacen inv : stocks) {
            InventarioAlmacen invOrigen = inventarioRepo
                    .findByUbicacionProductoLpn(codAlmacen, ubicacionOrigen, inv.getCodProducto(), codLpn)
                    .orElseThrow(() -> WmsException.conflict("Inconsistencia de inventario LPN"));

            invOrigen.setCantidadDisponible(invOrigen.getCantidadDisponible().subtract(inv.getCantidadDisponible()));
            if (invOrigen.getCantidadDisponible().compareTo(BigDecimal.ZERO) <= 0)
                inventarioRepo.delete(invOrigen);
            else
                inventarioRepo.save(invOrigen);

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
            invDestino.setCantidadDisponible(invDestino.getCantidadDisponible().add(inv.getCantidadDisponible()));
            inventarioRepo.save(invDestino);

            // 301 = Almacenamiento LPN
            movimientoHelper.registrar(301, codAlmacen, codUsuario,
                    ubicacionOrigen, codUbicacionDestino, inv.getCodProducto(), codLpn,
                    null, null, inv.getCantidadDisponible(), null, null, null);
        }

        lpn.setCodUbicacion(codUbicacionDestino);
        lpnRepo.save(lpn);

        if (idTarea != null) {
            tareaRepo.findById(idTarea).ifPresent(t -> {
                t.setCodEstado("T"); // Terminada
                tareaRepo.save(t);
            });
        }
    }
}

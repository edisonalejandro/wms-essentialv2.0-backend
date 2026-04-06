package com.wms.essential.service.mantenedores;

import com.wms.essential.domain.UbicacionFisica;
import com.wms.essential.exception.WmsException;
import com.wms.essential.repository.InventarioAlmacenRepository;
import com.wms.essential.repository.UbicacionFisicaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UbicacionService {
    private final UbicacionFisicaRepository ubicacionRepo;
    private final InventarioAlmacenRepository inventarioRepo;

    public List<UbicacionFisica> listarPorAlmacen(String codAlmacen, String tipo) {
        if (tipo != null)
            return ubicacionRepo.findByCodAlmacenAndTipoUbicacionAndCodEstado(codAlmacen, tipo, "A");
        return ubicacionRepo.findByCodAlmacenAndCodEstado(codAlmacen, "A");
    }

    public UbicacionFisica obtener(String codUbicacion, String codAlmacen) {
        return ubicacionRepo.findByCodUbicacionAndCodAlmacen(codUbicacion, codAlmacen)
                .orElseThrow(() -> WmsException.notFound("Ubicación", codUbicacion));
    }

    @Transactional
    public UbicacionFisica crear(UbicacionFisica ubicacion) {
        if (ubicacionRepo.existsById(ubicacion.getCodUbicacion()))
            throw WmsException.conflict("Ya existe ubicación: " + ubicacion.getCodUbicacion());
        return ubicacionRepo.save(ubicacion);
    }

    @Transactional
    public UbicacionFisica actualizar(String codUbicacion, String codAlmacen, UbicacionFisica datos) {
        UbicacionFisica u = obtener(codUbicacion, codAlmacen);
        u.setTipoUbicacion(datos.getTipoUbicacion());
        u.setCalle(datos.getCalle());
        u.setHilera(datos.getHilera());
        u.setColumna(datos.getColumna());
        u.setNivel(datos.getNivel());
        u.setSecuenciaOrden(datos.getSecuenciaOrden());
        u.setCodEstado(datos.getCodEstado());
        u.setCapacidadMaxima(datos.getCapacidadMaxima());
        if (datos.getUnidadCapacidad() != null)
            u.setUnidadCapacidad(datos.getUnidadCapacidad());
        return ubicacionRepo.save(u);
    }

    /**
     * Valida que agregar {@code cantidadAAgregar} a la ubicación no supere su capacidad máxima.
     * Si la ubicación no tiene capacidad configurada (null), no hace nada.
     */
    public void validarCapacidad(String codAlmacen, String codUbicacion, BigDecimal cantidadAAgregar) {
        ubicacionRepo.findByCodUbicacionAndCodAlmacen(codUbicacion, codAlmacen)
                .ifPresent(ub -> {
                    if (ub.getCapacidadMaxima() == null) return; // sin límite
                    BigDecimal stockActual = inventarioRepo.sumStockPorUbicacion(codAlmacen, codUbicacion);
                    BigDecimal total = stockActual.add(cantidadAAgregar);
                    if (total.compareTo(ub.getCapacidadMaxima()) > 0)
                        throw WmsException.conflict(
                                "Capacidad excedida en " + codUbicacion +
                                ": máximo=" + ub.getCapacidadMaxima() +
                                " " + ub.getUnidadCapacidad() +
                                ", actual=" + stockActual +
                                ", a agregar=" + cantidadAAgregar);
                });
    }

    /** Calcula el porcentaje de ocupación de una ubicación (0-100). Retorna -1 si sin límite. */
    public double porcentajeOcupacion(String codAlmacen, String codUbicacion) {
        return ubicacionRepo.findByCodUbicacionAndCodAlmacen(codUbicacion, codAlmacen)
                .map(ub -> {
                    if (ub.getCapacidadMaxima() == null || ub.getCapacidadMaxima().compareTo(BigDecimal.ZERO) == 0)
                        return -1.0;
                    BigDecimal stock = inventarioRepo.sumStockPorUbicacion(codAlmacen, codUbicacion);
                    return stock.doubleValue() / ub.getCapacidadMaxima().doubleValue() * 100.0;
                }).orElse(-1.0);
    }
}

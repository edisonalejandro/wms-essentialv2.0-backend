package com.wms.essential.service.inventario;

import com.wms.essential.domain.InventarioAlmacen;
import com.wms.essential.domain.Producto;
import com.wms.essential.domain.StockMinimo;
import com.wms.essential.repository.InventarioAlmacenRepository;
import com.wms.essential.repository.ProductoRepository;
import com.wms.essential.repository.StockMinimoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
public class StockConsultaService {

    private final InventarioAlmacenRepository inventarioRepo;
    private final StockMinimoRepository stockMinimoRepo;
    private final ProductoRepository productoRepo;

    public List<InventarioAlmacen> consultarPorUbicacion(String codAlmacen, String codUbicacion) {
        return inventarioRepo.findByCodAlmacenAndCodUbicacion(codAlmacen, codUbicacion);
    }

    public List<InventarioAlmacen> consultarPorProducto(String codAlmacen, String codProducto) {
        return inventarioRepo.findByCodAlmacenAndCodProducto(codAlmacen, codProducto);
    }

    public List<InventarioAlmacen> consultarPorLpn(String codAlmacen, String codLpn) {
        return inventarioRepo.findByCodAlmacenAndCodLpn(codAlmacen, codLpn);
    }

    public List<InventarioAlmacen> buscarPorProducto(String codAlmacen, String filtro) {
        return inventarioRepo.buscarStockPorProducto(codAlmacen, filtro == null ? "" : filtro);
    }

    public BigDecimal stockTotal(String codAlmacen, String codProducto) {
        return inventarioRepo.sumStockDisponible(codAlmacen, codProducto);
    }

    /** Retorna productos cuyo stock físico total está por debajo del mínimo configurado */
    public List<Map<String, Object>> alertasStockMinimo(String codAlmacen) {
        List<StockMinimo> minimos = stockMinimoRepo.findByCodAlmacen(codAlmacen);
        List<Map<String, Object>> alertas = new ArrayList<>();
        for (StockMinimo sm : minimos) {
            BigDecimal disponible = inventarioRepo.sumStockTotal(codAlmacen, sm.getCodProducto());
            if (disponible.compareTo(sm.getCantidadMinima()) < 0) {
                String descripcion = productoRepo.findById(sm.getCodProducto())
                        .map(Producto::getDescripcion)
                        .orElse(sm.getCodProducto());
                Map<String, Object> alerta = new LinkedHashMap<>();
                alerta.put("codProducto",    sm.getCodProducto());
                alerta.put("descripcion",    descripcion);
                alerta.put("stockActual",    disponible);
                alerta.put("stockMinimo",    sm.getCantidadMinima());
                alerta.put("stockOptimo",    sm.getCantidadOptima());
                alerta.put("diferencia",     sm.getCantidadMinima().subtract(disponible));
                alertas.add(alerta);
            }
        }
        // ordenar por mayor déficit primero
        alertas.sort((a, b) -> ((BigDecimal) b.get("diferencia")).compareTo((BigDecimal) a.get("diferencia")));
        return alertas;
    }
}

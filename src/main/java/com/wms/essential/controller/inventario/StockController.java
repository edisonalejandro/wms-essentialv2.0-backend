package com.wms.essential.controller.inventario;

import com.wms.essential.domain.InventarioAlmacen;
import com.wms.essential.service.inventario.StockConsultaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/stock")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','SUP','OPE','OPEI')")
public class StockController {

    private final StockConsultaService svc;

    @GetMapping("/ubicacion")
    public List<InventarioAlmacen> porUbicacion(@RequestParam String codAlmacen,
                                                 @RequestParam String codUbicacion) {
        return svc.consultarPorUbicacion(codAlmacen, codUbicacion);
    }

    @GetMapping("/producto")
    public List<InventarioAlmacen> porProducto(@RequestParam String codAlmacen,
                                                @RequestParam String codProducto) {
        return svc.consultarPorProducto(codAlmacen, codProducto);
    }

    @GetMapping("/producto/total")
    public ResponseEntity<Map<String, Object>> totalProducto(@RequestParam String codAlmacen,
                                                              @RequestParam String codProducto) {
        BigDecimal total = svc.stockTotal(codAlmacen, codProducto);
        return ResponseEntity.ok(Map.of("codProducto", codProducto, "stockTotal", total));
    }

    @GetMapping("/lpn")
    public List<InventarioAlmacen> porLpn(@RequestParam String codAlmacen,
                                           @RequestParam String codLpn) {
        return svc.consultarPorLpn(codAlmacen, codLpn);
    }

    @GetMapping("/buscar")
    public List<InventarioAlmacen> buscar(@RequestParam String codAlmacen,
                                           @RequestParam(required = false) String filtro) {
        return svc.buscarPorProducto(codAlmacen, filtro);
    }

    @GetMapping("/alertas-minimo")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public List<Map<String, Object>> alertasMinimo(@RequestParam String codAlmacen) {
        return svc.alertasStockMinimo(codAlmacen);
    }
}

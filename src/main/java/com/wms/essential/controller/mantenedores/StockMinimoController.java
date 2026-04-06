package com.wms.essential.controller.mantenedores;

import com.wms.essential.domain.StockMinimo;
import com.wms.essential.service.mantenedores.StockMinimoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/stock-minimo")
@RequiredArgsConstructor
@Tag(name = "Stock Mínimo", description = "Configuración de cantidades mínimas por producto")
public class StockMinimoController {

    private final StockMinimoService stockMinimoService;

    @Operation(summary = "Listar stock mínimo por almacén")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<List<StockMinimo>> listar(@RequestParam String codAlmacen) {
        return ResponseEntity.ok(stockMinimoService.listarPorAlmacen(codAlmacen));
    }

    @Operation(summary = "Listar stock mínimo por producto")
    @GetMapping("/producto/{codProducto}")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<List<StockMinimo>> listarPorProducto(@PathVariable String codProducto) {
        return ResponseEntity.ok(stockMinimoService.listarPorProducto(codProducto));
    }

    @Operation(summary = "Guardar/actualizar stock mínimo")
    @PutMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<StockMinimo> guardar(@RequestBody StockMinimo stockMinimo) {
        return ResponseEntity.ok(stockMinimoService.guardar(stockMinimo));
    }

    @Operation(summary = "Eliminar stock mínimo")
    @DeleteMapping("/{codProducto}/{codAlmacen}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable String codProducto, @PathVariable String codAlmacen) {
        stockMinimoService.eliminar(codProducto, codAlmacen);
        return ResponseEntity.noContent().build();
    }
}

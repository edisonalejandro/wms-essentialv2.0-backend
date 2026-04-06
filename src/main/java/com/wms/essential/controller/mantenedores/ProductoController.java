package com.wms.essential.controller.mantenedores;

import com.wms.essential.domain.Producto;
import com.wms.essential.service.mantenedores.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/productos")
@RequiredArgsConstructor
@Tag(name = "Productos", description = "Catálogo de productos (SKUs)")
public class ProductoController {

    private final ProductoService productoService;

    @Operation(summary = "Listar productos")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<Page<Producto>> listar(
            @RequestParam(required = false) String descripcion,
            @RequestParam(required = false) String estado,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(productoService.buscar(descripcion, estado, pageable));
    }

    @Operation(summary = "Obtener producto por código")
    @GetMapping("/{cod}")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<Producto> obtener(@PathVariable String cod) {
        return ResponseEntity.ok(productoService.obtener(cod));
    }

    @Operation(summary = "Crear producto")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<Producto> crear(@RequestBody Producto producto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productoService.crear(producto));
    }

    @Operation(summary = "Actualizar producto")
    @PutMapping("/{cod}")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<Producto> actualizar(@PathVariable String cod, @RequestBody Producto producto) {
        return ResponseEntity.ok(productoService.actualizar(cod, producto));
    }

    @Operation(summary = "Desactivar producto")
    @DeleteMapping("/{cod}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> desactivar(@PathVariable String cod) {
        productoService.desactivar(cod);
        return ResponseEntity.noContent().build();
    }
}

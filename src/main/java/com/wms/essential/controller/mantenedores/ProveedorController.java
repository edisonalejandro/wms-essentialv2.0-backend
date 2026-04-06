package com.wms.essential.controller.mantenedores;

import com.wms.essential.domain.Proveedor;
import com.wms.essential.service.mantenedores.ProveedorService;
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
@RequestMapping("/api/v1/proveedores")
@RequiredArgsConstructor
@Tag(name = "Proveedores", description = "Gestión de proveedores")
public class ProveedorController {

    private final ProveedorService proveedorService;

    @Operation(summary = "Listar proveedores")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<Page<Proveedor>> listar(
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) String estado,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(proveedorService.buscar(nombre, estado, pageable));
    }

    @Operation(summary = "Obtener proveedor por código")
    @GetMapping("/{cod}")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<Proveedor> obtener(@PathVariable String cod) {
        return ResponseEntity.ok(proveedorService.obtener(cod));
    }

    @Operation(summary = "Crear proveedor")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<Proveedor> crear(@RequestBody Proveedor proveedor) {
        return ResponseEntity.status(HttpStatus.CREATED).body(proveedorService.crear(proveedor));
    }

    @Operation(summary = "Actualizar proveedor")
    @PutMapping("/{cod}")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<Proveedor> actualizar(@PathVariable String cod, @RequestBody Proveedor proveedor) {
        return ResponseEntity.ok(proveedorService.actualizar(cod, proveedor));
    }

    @Operation(summary = "Desactivar proveedor")
    @DeleteMapping("/{cod}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> desactivar(@PathVariable String cod) {
        proveedorService.desactivar(cod);
        return ResponseEntity.noContent().build();
    }
}

package com.wms.essential.controller.mantenedores;

import com.wms.essential.domain.CodigoBarra;
import com.wms.essential.service.mantenedores.CodigoBarraService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/productos")
@RequiredArgsConstructor
@Tag(name = "Códigos de Barra", description = "Códigos de barra por producto")
public class CodigoBarraController {

    private final CodigoBarraService codigoBarraService;

    @Operation(summary = "Listar códigos de barra de un producto")
    @GetMapping("/{codProducto}/codigos-barra")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<List<CodigoBarra>> listar(@PathVariable String codProducto) {
        return ResponseEntity.ok(codigoBarraService.listarPorProducto(codProducto));
    }

    @Operation(summary = "Buscar producto por código de barra")
    @GetMapping("/codigos-barra/{codigo}")
    @PreAuthorize("hasAnyRole('ADMIN','SUP','OP')")
    public ResponseEntity<CodigoBarra> buscarPorCodigo(@PathVariable String codigo) {
        return ResponseEntity.ok(codigoBarraService.buscarPorCodigo(codigo));
    }

    @Operation(summary = "Agregar código de barra")
    @PostMapping("/{codProducto}/codigos-barra")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<CodigoBarra> crear(@PathVariable String codProducto, @RequestBody CodigoBarra datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(codigoBarraService.crear(codProducto, datos));
    }

    @Operation(summary = "Actualizar código de barra")
    @PutMapping("/codigos-barra/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<CodigoBarra> actualizar(@PathVariable Long id, @RequestBody CodigoBarra datos) {
        return ResponseEntity.ok(codigoBarraService.actualizar(id, datos));
    }

    @Operation(summary = "Eliminar código de barra")
    @DeleteMapping("/codigos-barra/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        codigoBarraService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}

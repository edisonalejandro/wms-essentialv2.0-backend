package com.wms.essential.controller.mantenedores;

import com.wms.essential.domain.Almacen;
import com.wms.essential.service.mantenedores.AlmacenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/almacenes")
@RequiredArgsConstructor
@Tag(name = "Almacenes", description = "Gestión de almacenes")
public class AlmacenController {
    private final AlmacenService almacenService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Listar almacenes")
    public ResponseEntity<List<Almacen>> listar() {
        return ResponseEntity.ok(almacenService.listar());
    }

    @GetMapping("/{cod}")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    @Operation(summary = "Obtener almacén")
    public ResponseEntity<Almacen> obtener(@PathVariable String cod) {
        return ResponseEntity.ok(almacenService.obtener(cod));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Crear almacén")
    public ResponseEntity<Almacen> crear(@RequestBody Almacen almacen) {
        return ResponseEntity.status(HttpStatus.CREATED).body(almacenService.crear(almacen));
    }

    @PutMapping("/{cod}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualizar almacén")
    public ResponseEntity<Almacen> actualizar(@PathVariable String cod, @RequestBody Almacen almacen) {
        return ResponseEntity.ok(almacenService.actualizar(cod, almacen));
    }
}

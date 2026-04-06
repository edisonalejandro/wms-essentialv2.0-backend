package com.wms.essential.controller.mantenedores;

import com.wms.essential.domain.ClaseArticulo;
import com.wms.essential.domain.FamiliaArticulo;
import com.wms.essential.service.mantenedores.FamiliaClaseService;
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
import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "Familias y Clases", description = "Clasificación de artículos")
public class FamiliaClaseController {

    private final FamiliaClaseService familiaClaseService;

    // ── Familias ──────────────────────────────────────────────────

    @Operation(summary = "Listar familias")
    @GetMapping("/api/v1/familias")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<Page<FamiliaArticulo>> listarFamilias(
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) String estado,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(familiaClaseService.buscarFamilias(nombre, estado, pageable));
    }

    @Operation(summary = "Listar familias activas (sin paginar)")
    @GetMapping("/api/v1/familias/activas")
    @PreAuthorize("hasAnyRole('ADMIN','SUP','OP')")
    public ResponseEntity<List<FamiliaArticulo>> listarFamiliasActivas() {
        return ResponseEntity.ok(familiaClaseService.listarFamiliasActivas());
    }

    @Operation(summary = "Obtener familia")
    @GetMapping("/api/v1/familias/{cod}")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<FamiliaArticulo> obtenerFamilia(@PathVariable String cod) {
        return ResponseEntity.ok(familiaClaseService.obtenerFamilia(cod));
    }

    @Operation(summary = "Crear familia")
    @PostMapping("/api/v1/familias")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<FamiliaArticulo> crearFamilia(@RequestBody FamiliaArticulo familia) {
        return ResponseEntity.status(HttpStatus.CREATED).body(familiaClaseService.crearFamilia(familia));
    }

    @Operation(summary = "Actualizar familia")
    @PutMapping("/api/v1/familias/{cod}")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<FamiliaArticulo> actualizarFamilia(@PathVariable String cod, @RequestBody FamiliaArticulo familia) {
        return ResponseEntity.ok(familiaClaseService.actualizarFamilia(cod, familia));
    }

    @Operation(summary = "Desactivar familia")
    @DeleteMapping("/api/v1/familias/{cod}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> desactivarFamilia(@PathVariable String cod) {
        familiaClaseService.desactivarFamilia(cod);
        return ResponseEntity.noContent().build();
    }

    // ── Clases ────────────────────────────────────────────────────

    @Operation(summary = "Listar clases")
    @GetMapping("/api/v1/clases")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<Page<ClaseArticulo>> listarClases(
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) String codFamilia,
            @RequestParam(required = false) String estado,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(familiaClaseService.buscarClases(nombre, codFamilia, estado, pageable));
    }

    @Operation(summary = "Listar clases por familia")
    @GetMapping("/api/v1/familias/{codFamilia}/clases")
    @PreAuthorize("hasAnyRole('ADMIN','SUP','OP')")
    public ResponseEntity<List<ClaseArticulo>> listarClasesPorFamilia(@PathVariable String codFamilia) {
        return ResponseEntity.ok(familiaClaseService.listarClasesPorFamilia(codFamilia));
    }

    @Operation(summary = "Obtener clase")
    @GetMapping("/api/v1/clases/{cod}")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<ClaseArticulo> obtenerClase(@PathVariable String cod) {
        return ResponseEntity.ok(familiaClaseService.obtenerClase(cod));
    }

    @Operation(summary = "Crear clase")
    @PostMapping("/api/v1/clases")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<ClaseArticulo> crearClase(@RequestBody ClaseArticulo clase) {
        return ResponseEntity.status(HttpStatus.CREATED).body(familiaClaseService.crearClase(clase));
    }

    @Operation(summary = "Actualizar clase")
    @PutMapping("/api/v1/clases/{cod}")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<ClaseArticulo> actualizarClase(@PathVariable String cod, @RequestBody ClaseArticulo clase) {
        return ResponseEntity.ok(familiaClaseService.actualizarClase(cod, clase));
    }

    @Operation(summary = "Desactivar clase")
    @DeleteMapping("/api/v1/clases/{cod}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> desactivarClase(@PathVariable String cod) {
        familiaClaseService.desactivarClase(cod);
        return ResponseEntity.noContent().build();
    }
}

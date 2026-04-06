package com.wms.essential.controller.mantenedores;

import com.wms.essential.domain.UbicacionFisica;
import com.wms.essential.service.mantenedores.UbicacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/ubicaciones")
@RequiredArgsConstructor
@Tag(name = "Ubicaciones", description = "Ubicaciones físicas del almacén")
public class UbicacionController {
    private final UbicacionService ubicacionService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUP','OPE','OPEI')")
    @Operation(summary = "Listar ubicaciones del almacén")
    public ResponseEntity<List<UbicacionFisica>> listar(
            @RequestAttribute("codAlmacen") String codAlmacen,
            @RequestParam(required = false) String tipo) {
        return ResponseEntity.ok(ubicacionService.listarPorAlmacen(codAlmacen, tipo));
    }

    @GetMapping("/{cod}")
    @PreAuthorize("hasAnyRole('ADMIN','SUP','OPE','OPEI')")
    @Operation(summary = "Obtener ubicación")
    public ResponseEntity<UbicacionFisica> obtener(
            @PathVariable String cod,
            @RequestAttribute("codAlmacen") String codAlmacen) {
        return ResponseEntity.ok(ubicacionService.obtener(cod, codAlmacen));
    }

    @GetMapping("/{cod}/ocupacion")
    @PreAuthorize("hasAnyRole('ADMIN','SUP','OPE','OPEI')")
    @Operation(summary = "Porcentaje de ocupación de la ubicación")
    public ResponseEntity<Double> ocupacion(
            @PathVariable String cod,
            @RequestAttribute("codAlmacen") String codAlmacen) {
        return ResponseEntity.ok(ubicacionService.porcentajeOcupacion(codAlmacen, cod));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    @Operation(summary = "Crear ubicación")
    public ResponseEntity<UbicacionFisica> crear(@RequestBody UbicacionFisica ubicacion) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ubicacionService.crear(ubicacion));
    }

    @PutMapping("/{cod}")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    @Operation(summary = "Actualizar ubicación")
    public ResponseEntity<UbicacionFisica> actualizar(
            @PathVariable String cod,
            @RequestAttribute("codAlmacen") String codAlmacen,
            @RequestBody UbicacionFisica datos) {
        return ResponseEntity.ok(ubicacionService.actualizar(cod, codAlmacen, datos));
    }
}

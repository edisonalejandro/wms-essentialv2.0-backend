package com.wms.essential.controller.mantenedores;

import com.wms.essential.domain.Parametro;
import com.wms.essential.service.mantenedores.ParametroService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/parametros")
@RequiredArgsConstructor
@Tag(name = "Parámetros", description = "Configuración del sistema por almacén")
public class ParametroController {

    private final ParametroService parametroService;

    @Operation(summary = "Listar parámetros por almacén")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<List<Parametro>> listar(@RequestParam String codAlmacen) {
        return ResponseEntity.ok(parametroService.listarPorAlmacen(codAlmacen));
    }

    @Operation(summary = "Obtener parámetro")
    @GetMapping("/{codParametro}")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<Parametro> obtener(
            @PathVariable String codParametro,
            @RequestParam String codAlmacen) {
        return ResponseEntity.ok(parametroService.obtener(codParametro, codAlmacen));
    }

    @Operation(summary = "Crear o actualizar parámetro")
    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Parametro> guardar(@RequestBody Parametro parametro) {
        return ResponseEntity.ok(parametroService.guardar(parametro));
    }

    @Operation(summary = "Actualizar valor de parámetro")
    @PatchMapping("/{codParametro}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Parametro> actualizarValor(
            @PathVariable String codParametro,
            @RequestParam String codAlmacen,
            @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(parametroService.actualizar(codParametro, codAlmacen, body.get("valor")));
    }
}

package com.wms.essential.controller.inventario;

import com.wms.essential.domain.InventarioAlmacen;
import com.wms.essential.service.inventario.InventarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/consultas")
@RequiredArgsConstructor
@Tag(name = "Consultas RF", description = "Consultas de inventario desde dispositivos RF/mobile")
public class ConsultasRfController {

    private final InventarioService inventarioService;

    @Operation(summary = "Stock completo en una ubicación")
    @GetMapping("/ubicacion/{cod}")
    public ResponseEntity<List<InventarioAlmacen>> porUbicacion(
            @PathVariable String cod,
            @RequestAttribute("codAlmacen") String codAlmacen) {
        return ResponseEntity.ok(inventarioService.consultarPorUbicacion(codAlmacen, cod));
    }

    @Operation(summary = "Ubicaciones con stock de un producto")
    @GetMapping("/producto/{cod}")
    public ResponseEntity<List<InventarioAlmacen>> porProducto(
            @PathVariable String cod,
            @RequestAttribute("codAlmacen") String codAlmacen) {
        return ResponseEntity.ok(inventarioService.consultarPorProducto(codAlmacen, cod));
    }

    @Operation(summary = "Detalle de contenido de un LPN")
    @GetMapping("/lpn/{cod}")
    public ResponseEntity<List<InventarioAlmacen>> porLpn(
            @PathVariable String cod,
            @RequestAttribute("codAlmacen") String codAlmacen) {
        return ResponseEntity.ok(inventarioService.consultarPorLpn(codAlmacen, cod));
    }
}

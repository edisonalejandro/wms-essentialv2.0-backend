package com.wms.essential.controller.rf;

import com.wms.essential.domain.InventarioAlmacen;
import com.wms.essential.service.rf.ReubicacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/rf/reubicacion")
@RequiredArgsConstructor
@Tag(name = "RF - Reubicación", description = "Endpoints de reubicación de LPN para operadores RF")
public class ReubicacionController {

    private final ReubicacionService reubicacionService;

    @GetMapping("/lpn/{codLpn}")
    @PreAuthorize("hasAnyRole('OPE','OPEI','SUP')")
    @Operation(summary = "Consultar inventario actual de un LPN")
    public ResponseEntity<List<InventarioAlmacen>> consultarLpn(
            @PathVariable String codLpn,
            @RequestAttribute("codAlmacen") String codAlmacen) {
        return ResponseEntity.ok(reubicacionService.consultarLpn(codAlmacen, codLpn));
    }

    @PostMapping("/lpn/{codLpn}")
    @PreAuthorize("hasAnyRole('OPE','OPEI','SUP')")
    @Operation(summary = "Reubicar LPN a nueva ubicación")
    public ResponseEntity<Void> reubicar(
            @PathVariable String codLpn,
            @RequestAttribute("codAlmacen") String codAlmacen,
            @RequestAttribute("codUsuario") String codUsuario,
            @RequestBody ReubicarRequest req) {
        reubicacionService.reubicarLpn(codAlmacen, codLpn, req.codUbicacionDestino(), codUsuario);
        return ResponseEntity.ok().build();
    }

    public record ReubicarRequest(String codUbicacionDestino) {}
}

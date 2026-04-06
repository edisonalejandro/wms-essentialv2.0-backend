package com.wms.essential.controller.inventario;

import com.wms.essential.service.inventario.AjusteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/inventario/ajustes")
@RequiredArgsConstructor
@Tag(name = "Inventario - Ajustes", description = "Ajuste manual de stock")
public class AjusteController {

    private final AjusteService ajusteService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUP','OPEI')")
    @Operation(summary = "Realizar ajuste de inventario")
    public ResponseEntity<Void> ajustar(
            @RequestAttribute("codAlmacen") String codAlmacen,
            @RequestAttribute("codUsuario") String codUsuario,
            @RequestBody AjusteRequest req) {
        ajusteService.ajustar(codAlmacen, req.codUbicacion(), req.codProducto(),
                req.codLpn(), req.cantidadNueva(), codUsuario, req.motivo());
        return ResponseEntity.ok().build();
    }

    public record AjusteRequest(
            String codUbicacion,
            String codProducto,
            String codLpn,
            BigDecimal cantidadNueva,
            String motivo
    ) {}
}

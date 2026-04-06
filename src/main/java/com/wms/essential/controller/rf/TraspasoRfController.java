package com.wms.essential.controller.rf;

import com.wms.essential.domain.InventarioAlmacen;
import com.wms.essential.service.rf.TraspasoRfService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/rf/traspaso")
@RequiredArgsConstructor
@Tag(name = "RF - Traspaso", description = "Traspaso de contenido entre LPNs para operadores RF")
public class TraspasoRfController {

    private final TraspasoRfService traspasoService;

    @GetMapping("/lpn/{codLpn}")
    @PreAuthorize("hasAnyRole('OPE','OPEI','SUP','ADMIN')")
    @Operation(summary = "Consultar contenido del LPN origen")
    public ResponseEntity<List<InventarioAlmacen>> consultarLpn(
            @PathVariable String codLpn,
            @RequestAttribute("codAlmacen") String codAlmacen) {
        return ResponseEntity.ok(traspasoService.consultarLpn(codAlmacen, codLpn));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('OPE','OPEI','SUP','ADMIN')")
    @Operation(summary = "Traspasar inventario de LPN origen a LPN destino")
    public ResponseEntity<Void> traspasar(
            @RequestAttribute("codAlmacen") String codAlmacen,
            @RequestAttribute("codUsuario") String codUsuario,
            @RequestBody TraspasoRequest req) {
        traspasoService.traspasar(codAlmacen, req.codLpnOrigen(), req.codLpnDestino(), codUsuario);
        return ResponseEntity.ok().build();
    }

    public record TraspasoRequest(String codLpnOrigen, String codLpnDestino) {}
}

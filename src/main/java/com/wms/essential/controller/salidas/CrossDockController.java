package com.wms.essential.controller.salidas;

import com.wms.essential.domain.CrossDock;
import com.wms.essential.service.salidas.CrossDockService;
import com.wms.essential.service.salidas.CrossDockService.EjecutarCrossDockRequest;
import com.wms.essential.service.salidas.CrossDockService.OportunidadCrossDock;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/cross-dock")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class CrossDockController {

    private final CrossDockService svc;

    /**
     * Detectar oportunidades de cross-dock para un producto recién recibido.
     * Llamado por RF justo después de confirmar una línea de recepción.
     */
    @GetMapping("/oportunidades")
    public ResponseEntity<List<OportunidadCrossDock>> oportunidades(
            @RequestParam String codAlmacen,
            @RequestParam String codProducto,
            @RequestParam BigDecimal cantidad) {
        return ResponseEntity.ok(svc.detectarOportunidades(codAlmacen, codProducto, cantidad));
    }

    /**
     * Ejecutar cross-dock: asignar mercadería recibida a un pedido saliente.
     */
    @PostMapping("/ejecutar")
    public ResponseEntity<Void> ejecutar(
            @RequestBody EjecutarCrossDockRequest req,
            Authentication auth) {
        svc.ejecutarCrossDock(req);
        return ResponseEntity.ok().build();
    }

    /**
     * Historial de operaciones cross-dock (vista ADM).
     */
    @GetMapping("/historial")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<List<CrossDock>> historial(@RequestParam String codAlmacen) {
        return ResponseEntity.ok(svc.historial(codAlmacen));
    }
}

package com.wms.essential.controller.transito;

import com.wms.essential.service.transito.TransitoService;
import com.wms.essential.service.transito.TransitoService.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/transito")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','SUP')")
public class TransitoController {

    private final TransitoService svc;

    @GetMapping("/dashboard")
    public ResponseEntity<TransitoDashboardDTO> dashboard(@RequestParam String codAlmacen) {
        return ResponseEntity.ok(svc.getDashboard(codAlmacen));
    }

    @GetMapping("/salidas")
    public ResponseEntity<List<TransitoSalidaDTO>> salidas(@RequestParam String codAlmacen) {
        return ResponseEntity.ok(svc.getSalidas(codAlmacen));
    }

    @GetMapping("/entradas")
    public ResponseEntity<List<TransitoEntradaDTO>> entradas(@RequestParam String codAlmacen) {
        return ResponseEntity.ok(svc.getEntradas(codAlmacen));
    }
}

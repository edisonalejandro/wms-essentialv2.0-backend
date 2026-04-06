package com.wms.essential.controller.kpi;

import com.wms.essential.dto.kpi.DashboardResumenDTO;
import com.wms.essential.dto.kpi.KpiOperadorDTO;
import com.wms.essential.dto.kpi.MovimientoMensualDTO;
import com.wms.essential.service.kpi.KpiService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/kpi")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','SUP')")
public class KpiController {

    private final KpiService svc;

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardResumenDTO> dashboard(@RequestParam String codAlmacen) {
        return ResponseEntity.ok(svc.dashboardResumen(codAlmacen));
    }

    @GetMapping("/recepciones")
    public ResponseEntity<List<KpiOperadorDTO>> recepciones(
            @RequestParam String codAlmacen,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ResponseEntity.ok(svc.kpiRecepciones(codAlmacen, desde, hasta));
    }

    @GetMapping("/picking")
    public ResponseEntity<List<KpiOperadorDTO>> picking(
            @RequestParam String codAlmacen,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ResponseEntity.ok(svc.kpiPicking(codAlmacen, desde, hasta));
    }

    @GetMapping("/packing")
    public ResponseEntity<List<KpiOperadorDTO>> packing(
            @RequestParam String codAlmacen,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ResponseEntity.ok(svc.kpiPacking(codAlmacen, desde, hasta));
    }

    @GetMapping("/almacenaje")
    public ResponseEntity<List<KpiOperadorDTO>> almacenaje(
            @RequestParam String codAlmacen,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ResponseEntity.ok(svc.kpiAlmacenaje(codAlmacen, desde, hasta));
    }

    @GetMapping("/movimiento-mensual")
    public ResponseEntity<List<MovimientoMensualDTO>> movimientoMensual(
            @RequestParam String codAlmacen,
            @RequestParam(defaultValue = "#{T(java.time.LocalDate).now().getYear()}") int anio) {
        return ResponseEntity.ok(svc.movimientoMensual(codAlmacen, anio));
    }

    @GetMapping("/picking-activo")
    public ResponseEntity<List<KpiService.OlaActivaDTO>> pickingActivo(
            @RequestParam String codAlmacen) {
        return ResponseEntity.ok(svc.pickingActivo(codAlmacen));
    }
}

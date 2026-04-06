package com.wms.essential.controller.informes;

import com.wms.essential.service.informes.ProductividadService;
import com.wms.essential.service.informes.ProductividadService.ProductividadOperador;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/productividad")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','SUP')")
public class ProductividadController {

    private final ProductividadService svc;

    /**
     * KPI productividad de operadores de picking.
     * @param codAlmacen  Almacén a consultar
     * @param fechaDesde  Fecha inicio (inclusive), formato YYYY-MM-DD
     * @param fechaHasta  Fecha fin (inclusive), formato YYYY-MM-DD
     */
    @GetMapping
    public ResponseEntity<List<ProductividadOperador>> productividad(
            @RequestParam String codAlmacen,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaDesde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaHasta) {

        LocalDateTime desde = fechaDesde.atStartOfDay();
        LocalDateTime hasta = fechaHasta.atTime(LocalTime.MAX);
        return ResponseEntity.ok(svc.calcular(codAlmacen, desde, hasta));
    }
}

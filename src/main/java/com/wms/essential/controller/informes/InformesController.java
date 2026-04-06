package com.wms.essential.controller.informes;

import com.wms.essential.service.informes.InformesService;
import com.wms.essential.service.informes.InformesService.KardexLineaDTO;
import com.wms.essential.service.informes.TrazabilidadLoteService;
import com.wms.essential.service.informes.TrazabilidadLoteService.TrazabilidadPorDocumento;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/informes")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','SUP')")
public class InformesController {

    private final InformesService svc;
    private final TrazabilidadLoteService trazabilidadSvc;

    @GetMapping("/kardex")
    public ResponseEntity<List<KardexLineaDTO>> kardex(
            @RequestParam String codAlmacen,
            @RequestParam String codProducto,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaDesde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaHasta) {
        return ResponseEntity.ok(svc.kardex(codAlmacen, codProducto, fechaDesde, fechaHasta));
    }

    /** Trazabilidad de lote: qué pedidos recibieron unidades de un lote dado. */
    @GetMapping("/trazabilidad-lote")
    public ResponseEntity<List<TrazabilidadPorDocumento>> trazabilidadLote(
            @RequestParam String lote,
            @RequestParam(required = false) String codAlmacen) {
        return ResponseEntity.ok(trazabilidadSvc.buscarPorLote(lote, codAlmacen));
    }
}

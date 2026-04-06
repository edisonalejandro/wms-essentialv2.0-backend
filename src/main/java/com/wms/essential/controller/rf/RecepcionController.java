package com.wms.essential.controller.rf;

import com.wms.essential.domain.DetalleEntrada;
import com.wms.essential.domain.DocumentoEntrada;
import com.wms.essential.service.rf.RecepcionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/rf/recepcion")
@RequiredArgsConstructor
@Tag(name = "RF - Recepción", description = "Endpoints de recepción de mercadería para operadores RF")
public class RecepcionController {

    private final RecepcionService recepcionService;

    @GetMapping("/pendientes")
    @PreAuthorize("hasAnyRole('OPE','OPEI','SUP')")
    @Operation(summary = "Listar documentos de compra pendientes de recepción")
    public ResponseEntity<List<DocumentoEntrada>> pendientes(
            @RequestAttribute("codAlmacen") String codAlmacen) {
        return ResponseEntity.ok(recepcionService.listarPendientes(codAlmacen));
    }

    @GetMapping("/{nroDocumento}/detalles")
    @PreAuthorize("hasAnyRole('OPE','OPEI','SUP')")
    @Operation(summary = "Detalles del documento de entrada")
    public ResponseEntity<List<DetalleEntrada>> detalles(
            @PathVariable String nroDocumento,
            @RequestAttribute("codAlmacen") String codAlmacen) {
        return ResponseEntity.ok(recepcionService.obtenerDetalles(nroDocumento));
    }

    @PostMapping("/{nroDocumento}/lineas/{nroLinea}")
    @PreAuthorize("hasAnyRole('OPE','OPEI','SUP')")
    @Operation(summary = "Confirmar recepción de una línea. Retorna el LPN usado (escaneado o auto-generado)")
    public ResponseEntity<Map<String, String>> recibirLinea(
            @PathVariable String nroDocumento,
            @PathVariable String nroLinea,
            @RequestAttribute("codAlmacen") String codAlmacen,
            @RequestAttribute("codUsuario") String codUsuario,
            @RequestBody RecibirLineaRequest req) {
        String lpnUsado = recepcionService.recibirLinea(nroDocumento, nroLinea, codAlmacen, codUsuario,
                req.cantidadRecibida(), req.codLpn(), req.lote(), req.fechaVencimiento(), req.series());
        return ResponseEntity.ok(Map.of("codLpn", lpnUsado));
    }

    public record RecibirLineaRequest(BigDecimal cantidadRecibida, String codLpn, String lote,
                                      LocalDate fechaVencimiento, List<String> series) {}
}

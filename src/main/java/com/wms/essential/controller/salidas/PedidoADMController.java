package com.wms.essential.controller.salidas;

import com.wms.essential.domain.DetalleSalida;
import com.wms.essential.domain.DocumentoSalida;
import com.wms.essential.service.salidas.PedidoADMService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/pedidos")
@RequiredArgsConstructor
@Tag(name = "ADM - Pedidos", description = "Gestión de pedidos/documentos de salida")
public class PedidoADMController {

    private final PedidoADMService service;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    @Operation(summary = "Listar pedidos con filtros")
    public ResponseEntity<Page<DocumentoSalida>> buscar(
            @RequestAttribute("codAlmacen") String codAlmacen,
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) String codCliente,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            Pageable pageable) {
        return ResponseEntity.ok(service.buscar(codAlmacen, estado, codCliente, desde, hasta, pageable));
    }

    @GetMapping("/{nroDocumento}")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<DocumentoSalida> obtener(@PathVariable String nroDocumento) {
        return ResponseEntity.ok(service.obtener(nroDocumento));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    @Operation(summary = "Crear nuevo pedido")
    public ResponseEntity<DocumentoSalida> crear(
            @RequestAttribute("codAlmacen") String codAlmacen,
            @RequestAttribute("codUsuario") String codUsuario,
            @RequestBody CrearPedidoRequest req) {
        return ResponseEntity.status(201).body(
                service.crear(req.nroDocumento(), codAlmacen, req.tipoDocumento(),
                        req.codCliente(), req.fechaEmision(), req.observaciones(), codUsuario));
    }

    @PutMapping("/{nroDocumento}")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<DocumentoSalida> actualizar(
            @PathVariable String nroDocumento,
            @RequestBody ActualizarPedidoRequest req) {
        return ResponseEntity.ok(service.actualizar(nroDocumento, req.codCliente(), req.fechaEmision(), req.observaciones()));
    }

    @DeleteMapping("/{nroDocumento}")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<Void> anular(@PathVariable String nroDocumento) {
        service.anular(nroDocumento);
        return ResponseEntity.noContent().build();
    }

    // ── Líneas ──

    @GetMapping("/{nroDocumento}/lineas")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<List<DetalleSalida>> lineas(@PathVariable String nroDocumento) {
        return ResponseEntity.ok(service.obtenerDetalles(nroDocumento));
    }

    @PostMapping("/{nroDocumento}/lineas")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<DetalleSalida> agregarLinea(
            @PathVariable String nroDocumento,
            @RequestBody AgregarLineaRequest req) {
        return ResponseEntity.status(201).body(
                service.agregarLinea(nroDocumento, req.codProducto(), req.cantidadSolicitada(), req.observaciones()));
    }

    @PutMapping("/{nroDocumento}/lineas/{nroLinea}")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<DetalleSalida> actualizarLinea(
            @PathVariable String nroDocumento,
            @PathVariable String nroLinea,
            @RequestBody AgregarLineaRequest req) {
        return ResponseEntity.ok(service.actualizarLinea(nroDocumento, nroLinea, req.cantidadSolicitada(), req.observaciones()));
    }

    @DeleteMapping("/{nroDocumento}/lineas/{nroLinea}")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<Void> eliminarLinea(
            @PathVariable String nroDocumento,
            @PathVariable String nroLinea) {
        service.eliminarLinea(nroDocumento, nroLinea);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{nroDocumento}/lineas/{nroLinea}/cancelar")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<Void> cancelarLinea(
            @PathVariable String nroDocumento,
            @PathVariable String nroLinea) {
        service.cancelarLinea(nroDocumento, nroLinea);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{nroDocumento}/liberar")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    @Operation(summary = "Liberar pedido para picking")
    public ResponseEntity<DocumentoSalida> liberar(@PathVariable String nroDocumento) {
        return ResponseEntity.ok(service.liberarParaPicking(nroDocumento));
    }

    // ── Records ──
    public record CrearPedidoRequest(
            String nroDocumento, String tipoDocumento, String codCliente,
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaEmision,
            String observaciones) {}

    public record ActualizarPedidoRequest(
            String codCliente,
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaEmision,
            String observaciones) {}

    public record AgregarLineaRequest(
            String codProducto, BigDecimal cantidadSolicitada, String observaciones) {}
}

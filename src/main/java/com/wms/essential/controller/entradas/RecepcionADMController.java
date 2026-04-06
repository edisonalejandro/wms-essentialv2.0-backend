package com.wms.essential.controller.entradas;

import com.wms.essential.domain.DetalleEntrada;
import com.wms.essential.domain.DocumentoEntrada;
import com.wms.essential.service.entradas.RecepcionADMService;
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
@RequestMapping("/api/v1/recepciones")
@RequiredArgsConstructor
@Tag(name = "ADM - Recepciones", description = "Gestión de documentos de entrada (ADM)")
public class RecepcionADMController {

    private final RecepcionADMService service;

    // ─── Cabecera ───

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    @Operation(summary = "Listar recepciones con filtros")
    public ResponseEntity<Page<DocumentoEntrada>> buscar(
            @RequestAttribute("codAlmacen") String codAlmacen,
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) String codProveedor,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            Pageable pageable) {
        return ResponseEntity.ok(service.buscar(codAlmacen, estado, codProveedor, desde, hasta, pageable));
    }

    @GetMapping("/{nroDocumento}")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    @Operation(summary = "Obtener documento de entrada")
    public ResponseEntity<DocumentoEntrada> obtener(@PathVariable String nroDocumento) {
        return ResponseEntity.ok(service.obtener(nroDocumento));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    @Operation(summary = "Crear nuevo documento de entrada")
    public ResponseEntity<DocumentoEntrada> crear(
            @RequestAttribute("codAlmacen") String codAlmacen,
            @RequestAttribute("codUsuario") String codUsuario,
            @RequestBody CrearDocumentoRequest req) {
        return ResponseEntity.status(201).body(
                service.crear(req.nroDocumento(), codAlmacen, req.tipoDocumento(),
                        req.codProveedor(), req.nroDocOrigen(),
                        req.fechaEmision(), req.observaciones(), codUsuario));
    }

    @PutMapping("/{nroDocumento}")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    @Operation(summary = "Actualizar cabecera del documento")
    public ResponseEntity<DocumentoEntrada> actualizarCabecera(
            @PathVariable String nroDocumento,
            @RequestBody ActualizarCabeceraRequest req) {
        return ResponseEntity.ok(service.actualizarCabecera(
                nroDocumento, req.codProveedor(), req.nroDocOrigen(),
                req.fechaEmision(), req.observaciones()));
    }

    @DeleteMapping("/{nroDocumento}")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    @Operation(summary = "Anular documento de entrada")
    public ResponseEntity<Void> anular(@PathVariable String nroDocumento) {
        service.anular(nroDocumento);
        return ResponseEntity.noContent().build();
    }

    // ─── Líneas ───

    @GetMapping("/{nroDocumento}/lineas")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    @Operation(summary = "Obtener líneas del documento")
    public ResponseEntity<List<DetalleEntrada>> obtenerLineas(@PathVariable String nroDocumento) {
        return ResponseEntity.ok(service.obtenerDetalles(nroDocumento));
    }

    @PostMapping("/{nroDocumento}/lineas")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    @Operation(summary = "Agregar línea al documento")
    public ResponseEntity<DetalleEntrada> agregarLinea(
            @PathVariable String nroDocumento,
            @RequestBody AgregarLineaRequest req) {
        return ResponseEntity.status(201).body(
                service.agregarLinea(nroDocumento, req.codProducto(), req.cantidadSolicitada(),
                        req.lote(), req.fechaVencimiento(), req.observaciones()));
    }

    @PutMapping("/{nroDocumento}/lineas/{nroLinea}")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    @Operation(summary = "Actualizar línea del documento")
    public ResponseEntity<DetalleEntrada> actualizarLinea(
            @PathVariable String nroDocumento,
            @PathVariable String nroLinea,
            @RequestBody AgregarLineaRequest req) {
        return ResponseEntity.ok(service.actualizarLinea(
                nroDocumento, nroLinea, req.cantidadSolicitada(),
                req.lote(), req.fechaVencimiento(), req.observaciones()));
    }

    @DeleteMapping("/{nroDocumento}/lineas/{nroLinea}")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    @Operation(summary = "Eliminar línea del documento")
    public ResponseEntity<Void> eliminarLinea(
            @PathVariable String nroDocumento,
            @PathVariable String nroLinea) {
        service.eliminarLinea(nroDocumento, nroLinea);
        return ResponseEntity.noContent().build();
    }

    // ─── Confirmación ───

    @PostMapping("/{nroDocumento}/confirmar")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    @Operation(summary = "Confirmar/cerrar documento de entrada")
    public ResponseEntity<DocumentoEntrada> confirmar(@PathVariable String nroDocumento) {
        return ResponseEntity.ok(service.confirmar(nroDocumento));
    }

    @GetMapping("/{nroDocumento}/diferencias")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    @Operation(summary = "Líneas con diferencias entre cantidad solicitada y recibida")
    public ResponseEntity<List<DetalleEntrada>> diferencias(@PathVariable String nroDocumento) {
        return ResponseEntity.ok(service.obtenerDiferencias(nroDocumento));
    }

    // ─── Request records ───

    public record CrearDocumentoRequest(
            String nroDocumento, String tipoDocumento, String codProveedor,
            String nroDocOrigen, @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaEmision,
            String observaciones) {}

    public record ActualizarCabeceraRequest(
            String codProveedor, String nroDocOrigen,
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaEmision,
            String observaciones) {}

    public record AgregarLineaRequest(
            String codProducto, BigDecimal cantidadSolicitada, String lote,
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaVencimiento,
            String observaciones) {}
}

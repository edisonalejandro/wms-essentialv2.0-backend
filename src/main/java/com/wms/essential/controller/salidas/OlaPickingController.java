package com.wms.essential.controller.salidas;

import com.wms.essential.domain.DetalleSalida;
import com.wms.essential.domain.Ola;
import com.wms.essential.service.salidas.OlaPickingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/olas")
@RequiredArgsConstructor
@Tag(name = "ADM - Olas de Picking", description = "Gestión de olas de preparación de pedidos")
public class OlaPickingController {

    private final OlaPickingService service;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    @Operation(summary = "Listar olas con filtros")
    public ResponseEntity<Page<Ola>> buscar(
            @RequestAttribute("codAlmacen") String codAlmacen,
            @RequestParam(required = false) String estado,
            Pageable pageable) {
        return ResponseEntity.ok(service.buscar(codAlmacen, estado, pageable));
    }

    @GetMapping("/{idOla}")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<Ola> obtener(@PathVariable Long idOla) {
        return ResponseEntity.ok(service.obtener(idOla));
    }

    @GetMapping("/{idOla}/estado")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    @Operation(summary = "Estado de avance del picking de la ola")
    public ResponseEntity<Map<String, Object>> estado(@PathVariable Long idOla) {
        return ResponseEntity.ok(service.obtenerEstado(idOla));
    }

    @GetMapping("/{idOla}/documentos")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<List<String>> documentos(@PathVariable Long idOla) {
        return ResponseEntity.ok(service.obtenerDocumentos(idOla));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    @Operation(summary = "Generar nueva ola desde pedidos")
    public ResponseEntity<Ola> generar(
            @RequestAttribute("codAlmacen") String codAlmacen,
            @RequestAttribute("codUsuario") String codUsuario,
            @RequestBody GenerarOlaRequest req) {
        return ResponseEntity.status(201).body(
                service.generarOla(codAlmacen, req.nrosDocSalida(), req.tipoOla(),
                        req.prioridad(), req.codOperador(), codUsuario));
    }

    @PostMapping("/{idOla}/iniciar")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    @Operation(summary = "Iniciar proceso de picking")
    public ResponseEntity<Ola> iniciar(@PathVariable Long idOla) {
        return ResponseEntity.ok(service.iniciarPicking(idOla));
    }

    @PostMapping("/{idOla}/cerrar")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    @Operation(summary = "Cerrar ola (pasar pedidos a estado Empacado)")
    public ResponseEntity<Ola> cerrar(@PathVariable Long idOla) {
        return ResponseEntity.ok(service.cerrarOla(idOla));
    }

    @PostMapping("/{idOla}/documentos/{nroDocumento}/lineas/{nroLinea}/picking")
    @PreAuthorize("hasAnyRole('ADMIN','SUP','OPE','OPEI')")
    @Operation(summary = "Confirmar picking de una línea (RF + ADM)")
    public ResponseEntity<DetalleSalida> confirmarLinea(
            @PathVariable Long idOla,
            @PathVariable String nroDocumento,
            @PathVariable String nroLinea,
            @RequestAttribute("codUsuario") String codUsuario,
            @RequestBody ConfirmarLineaRequest req) {
        return ResponseEntity.ok(service.confirmarLineaPicking(idOla, nroDocumento, nroLinea,
                req.cantidadPickeada(), codUsuario));
    }

    public record GenerarOlaRequest(
            List<String> nrosDocSalida, String tipoOla, Integer prioridad, String codOperador) {}

    public record ConfirmarLineaRequest(BigDecimal cantidadPickeada) {}
}

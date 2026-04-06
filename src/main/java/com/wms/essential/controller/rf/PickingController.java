package com.wms.essential.controller.rf;

import com.wms.essential.domain.DetallePicking;
import com.wms.essential.domain.DocumentoSalida;
import com.wms.essential.service.rf.PickingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/rf/picking")
@RequiredArgsConstructor
@Tag(name = "RF - Picking", description = "Endpoints de picking para operadores RF")
public class PickingController {

    private final PickingService pickingService;

    @GetMapping("/pendientes")
    @PreAuthorize("hasAnyRole('OPE','OPEI','SUP')")
    @Operation(summary = "Documentos de salida pendientes de picking")
    public ResponseEntity<List<DocumentoSalida>> pendientes(@RequestAttribute("codAlmacen") String codAlmacen) {
        return ResponseEntity.ok(pickingService.listarPendientes(codAlmacen));
    }

    @GetMapping("/{nroDocumento}/siguiente")
    @PreAuthorize("hasAnyRole('OPE','OPEI','SUP')")
    @Operation(summary = "Siguiente tarea de picking del documento")
    public ResponseEntity<DetallePicking> siguiente(
            @PathVariable String nroDocumento,
            @RequestAttribute("codAlmacen") String codAlmacen) {
        DetallePicking dp = pickingService.obtenerSiguienteTarea(nroDocumento, codAlmacen);
        if (dp == null) return ResponseEntity.noContent().build();
        return ResponseEntity.ok(dp);
    }

    @PostMapping("/confirmar/{idPicking}")
    @PreAuthorize("hasAnyRole('OPE','OPEI','SUP')")
    @Operation(summary = "Confirmar picking de una tarea")
    public ResponseEntity<Void> confirmar(
            @PathVariable Long idPicking,
            @RequestAttribute("codAlmacen") String codAlmacen,
            @RequestAttribute("codUsuario") String codUsuario,
            @RequestBody ConfirmarPickingRequest req) {
        pickingService.confirmarPicking(idPicking, codAlmacen, codUsuario, req.cantidadPickeada(), req.nroSerie());
        return ResponseEntity.ok().build();
    }

    public record ConfirmarPickingRequest(BigDecimal cantidadPickeada, String nroSerie) {}
}

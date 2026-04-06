package com.wms.essential.controller.rf;

import com.wms.essential.domain.Tarea;
import com.wms.essential.service.rf.AlmacenamientoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/rf/almacenamiento")
@RequiredArgsConstructor
@Tag(name = "RF - Almacenamiento", description = "Endpoints de almacenamiento (put-away) para operadores RF")
public class AlmacenamientoController {

    private final AlmacenamientoService almacenamientoService;

    @GetMapping("/tareas")
    @PreAuthorize("hasAnyRole('OPE','OPEI','SUP')")
    @Operation(summary = "Tareas de almacenamiento pendientes")
    public ResponseEntity<List<Tarea>> tareasPendientes(
            @RequestAttribute("codAlmacen") String codAlmacen,
            @RequestAttribute("codUsuario") String codUsuario) {
        return ResponseEntity.ok(almacenamientoService.obtenerTareasPendientes(codAlmacen, codUsuario));
    }

    @PostMapping("/lpn/{codLpn}")
    @PreAuthorize("hasAnyRole('OPE','OPEI','SUP')")
    @Operation(summary = "Almacenar LPN en ubicación destino")
    public ResponseEntity<Void> almacenar(
            @PathVariable String codLpn,
            @RequestAttribute("codAlmacen") String codAlmacen,
            @RequestAttribute("codUsuario") String codUsuario,
            @RequestBody AlmacenarRequest req) {
        almacenamientoService.almacenarLpn(codAlmacen, codLpn, req.codUbicacionDestino(), codUsuario, req.idTarea());
        return ResponseEntity.ok().build();
    }

    public record AlmacenarRequest(String codUbicacionDestino, Long idTarea) {}
}

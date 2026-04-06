package com.wms.essential.controller.entradas;

import com.wms.essential.domain.AgendaRecepcion;
import com.wms.essential.service.entradas.AgendaRecepcionService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/agenda-recepcion")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','SUP','OPEI','OPEI2')")
public class AgendaRecepcionController {

    private final AgendaRecepcionService svc;

    /** Vista semanal: devuelve los 7 días a partir de fechaInicio. */
    @GetMapping("/semana")
    public ResponseEntity<List<AgendaRecepcion>> semana(
            @RequestParam String codAlmacen,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio) {
        return ResponseEntity.ok(svc.listarSemana(codAlmacen, fechaInicio));
    }

    /** Vista de día: agenda del día especificado. */
    @GetMapping("/dia")
    public ResponseEntity<List<AgendaRecepcion>> dia(
            @RequestParam String codAlmacen,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return ResponseEntity.ok(svc.listarDia(codAlmacen, fecha));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<AgendaRecepcion> crear(
            @RequestBody AgendaRecepcion body,
            @AuthenticationPrincipal UserDetails user) {
        body.setCodUsuario(user.getUsername());
        return ResponseEntity.ok(svc.crear(body));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<AgendaRecepcion> actualizar(
            @PathVariable Long id,
            @RequestBody AgendaRecepcion body) {
        return ResponseEntity.ok(svc.actualizar(id, body));
    }

    /** Cambia estado: CO, AR, AT, CA. Body opcional: { "nroDocumento": "OC-001" } */
    @PatchMapping("/{id}/estado")
    public ResponseEntity<AgendaRecepcion> cambiarEstado(
            @PathVariable Long id,
            @RequestParam String estado,
            @RequestBody(required = false) Map<String, String> body) {
        String nroDoc = body != null ? body.get("nroDocumento") : null;
        return ResponseEntity.ok(svc.cambiarEstado(id, estado, nroDoc));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        svc.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}

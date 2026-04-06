package com.wms.essential.controller.inventario;

import com.wms.essential.domain.TareaReposicion;
import com.wms.essential.service.inventario.ReposicionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/reposicion")
@RequiredArgsConstructor
public class ReposicionController {

    private final ReposicionService svc;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public List<TareaReposicion> listarTodas(@RequestParam String codAlmacen) {
        return svc.listarTodas(codAlmacen);
    }

    @GetMapping("/pendientes")
    @PreAuthorize("hasAnyRole('ADMIN','SUP','OPEI')")
    public List<TareaReposicion> listarPendientes(@RequestParam String codAlmacen) {
        return svc.listarPendientes(codAlmacen);
    }

    @PostMapping("/generar")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<List<TareaReposicion>> generar(@RequestParam String codAlmacen,
                                                          @AuthenticationPrincipal UserDetails user) {
        List<TareaReposicion> generadas = svc.detectarYGenerarTareas(codAlmacen, user.getUsername());
        return ResponseEntity.ok(generadas);
    }

    @PostMapping("/{nroTarea}/confirmar")
    @PreAuthorize("hasAnyRole('ADMIN','SUP','OPEI')")
    public ResponseEntity<TareaReposicion> confirmar(@PathVariable String nroTarea,
                                                      @RequestBody Map<String, Object> body,
                                                      @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(svc.confirmarReposicion(
                nroTarea,
                (String) body.get("codUbicacionOrigen"),
                (String) body.get("codLpnOrigen"),
                new BigDecimal(body.get("cantidadRepuesta").toString()),
                user.getUsername()
        ));
    }

    @PatchMapping("/{nroTarea}/anular")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<TareaReposicion> anular(@PathVariable String nroTarea) {
        return ResponseEntity.ok(svc.anular(nroTarea));
    }
}

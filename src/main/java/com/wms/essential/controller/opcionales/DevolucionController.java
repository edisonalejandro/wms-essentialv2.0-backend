package com.wms.essential.controller.opcionales;

import com.wms.essential.domain.DevolucionRecepcion;
import com.wms.essential.service.opcionales.DevolucionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/devoluciones")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','SUP')")
public class DevolucionController {

    private final DevolucionService svc;

    @GetMapping
    public Page<DevolucionRecepcion> listar(@RequestParam String codAlmacen, Pageable pageable) {
        return svc.listar(codAlmacen, pageable);
    }

    @GetMapping("/por-documento/{nroDocumento}")
    public List<DevolucionRecepcion> porDocumento(@PathVariable String nroDocumento) {
        return svc.listarPorDocumento(nroDocumento);
    }

    @PostMapping
    public ResponseEntity<DevolucionRecepcion> registrar(@RequestBody Map<String, Object> body,
                                                          @AuthenticationPrincipal UserDetails user) {
        DevolucionRecepcion dev = svc.registrar(
                (String) body.get("nroDocumentoRc"),
                (String) body.get("codAlmacen"),
                (String) body.get("codProducto"),
                (String) body.get("codUbicacion"),
                new BigDecimal(body.get("cantidad").toString()),
                (String) body.get("motivo"),
                (String) body.get("observaciones"),
                user.getUsername()
        );
        return ResponseEntity.ok(dev);
    }

    @PatchMapping("/{nroDevolucion}/anular")
    public ResponseEntity<DevolucionRecepcion> anular(@PathVariable String nroDevolucion) {
        return ResponseEntity.ok(svc.anular(nroDevolucion));
    }
}

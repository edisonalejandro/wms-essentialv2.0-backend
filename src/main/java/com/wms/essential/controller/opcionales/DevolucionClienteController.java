package com.wms.essential.controller.opcionales;

import com.wms.essential.domain.DevolucionCliente;
import com.wms.essential.service.opcionales.DevolucionClienteService;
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
@RequestMapping("/api/v1/devoluciones-cliente")
@RequiredArgsConstructor
public class DevolucionClienteController {

    private final DevolucionClienteService svc;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public Page<DevolucionCliente> listar(@RequestParam String codAlmacen, Pageable pageable) {
        return svc.listar(codAlmacen, pageable);
    }

    @GetMapping("/pendientes")
    @PreAuthorize("hasAnyRole('ADMIN','SUP','OPEI')")
    public List<DevolucionCliente> listarPendientes(@RequestParam String codAlmacen) {
        return svc.listarPendientes(codAlmacen);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<DevolucionCliente> registrar(@RequestBody Map<String, Object> body,
                                                        @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(svc.registrar(
                (String) body.get("nroDocSalida"),
                (String) body.get("codAlmacen"),
                (String) body.get("codProducto"),
                (String) body.get("lote"),
                new BigDecimal(body.get("cantidadEsperada").toString()),
                (String) body.get("motivo"),
                (String) body.get("observaciones"),
                user.getUsername()
        ));
    }

    @PostMapping("/{nroDevolucion}/recibir")
    @PreAuthorize("hasAnyRole('ADMIN','SUP','OPEI')")
    public ResponseEntity<DevolucionCliente> recibir(@PathVariable String nroDevolucion,
                                                      @RequestBody Map<String, Object> body,
                                                      @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(svc.recibirInspeccion(
                nroDevolucion,
                new BigDecimal(body.getOrDefault("cantidadBuena", "0").toString()),
                new BigDecimal(body.getOrDefault("cantidadDanada", "0").toString()),
                new BigDecimal(body.getOrDefault("cantidadDestruir", "0").toString()),
                (String) body.get("codUbicacionDestino"),
                (String) body.get("codUbicacionCuarentena"),
                (String) body.get("observaciones"),
                user.getUsername()
        ));
    }

    @PatchMapping("/{nroDevolucion}/anular")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<DevolucionCliente> anular(@PathVariable String nroDevolucion) {
        return ResponseEntity.ok(svc.anular(nroDevolucion));
    }
}

package com.wms.essential.controller.inventario;

import com.wms.essential.domain.TomaDetalle;
import com.wms.essential.domain.TomaInventario;
import com.wms.essential.service.inventario.ConteoService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/conteos")
@RequiredArgsConstructor
public class ConteoController {

    private final ConteoService svc;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public Page<TomaInventario> listar(@RequestParam String codAlmacen,
                                        @RequestParam(required = false) String estado,
                                        @RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "15") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("fechaCreacion").descending());
        return svc.listar(codAlmacen, estado, pageable);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<TomaInventario> crear(@RequestBody Map<String, String> body) {
        String codAlmacen  = body.get("codAlmacen");
        String descripcion = body.get("descripcion");
        String codUsuario  = body.get("codUsuario");
        return ResponseEntity.ok(svc.crear(codAlmacen, descripcion, codUsuario));
    }

    @GetMapping("/{idToma}")
    @PreAuthorize("hasAnyRole('ADMIN','SUP','OPE','OPEI')")
    public ResponseEntity<TomaInventario> obtener(@PathVariable Long idToma) {
        return ResponseEntity.ok(svc.obtener(idToma));
    }

    @PostMapping("/{idToma}/ubicaciones")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<List<TomaDetalle>> agregarUbicacion(@PathVariable Long idToma,
                                                               @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(svc.agregarUbicacion(idToma, body.get("codUbicacion")));
    }

    @GetMapping("/{idToma}/detalle")
    @PreAuthorize("hasAnyRole('ADMIN','SUP','OPE','OPEI')")
    public List<TomaDetalle> detalle(@PathVariable Long idToma) {
        return svc.listarDetalle(idToma);
    }

    @GetMapping("/{idToma}/diferencias")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public List<TomaDetalle> diferencias(@PathVariable Long idToma) {
        return svc.diferencias(idToma);
    }

    @PostMapping("/detalle/{idTomaDetalle}/conteo")
    @PreAuthorize("hasAnyRole('ADMIN','SUP','OPE','OPEI')")
    public ResponseEntity<TomaDetalle> registrarConteo(@PathVariable Long idTomaDetalle,
                                                        @RequestBody Map<String, Object> body) {
        BigDecimal cantidad = new BigDecimal(body.get("cantidadContada").toString());
        String codUsuario   = (String) body.get("codUsuario");
        return ResponseEntity.ok(svc.registrarConteo(idTomaDetalle, cantidad, codUsuario));
    }

    @PostMapping("/{idToma}/ajustar")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<Map<String, Object>> aplicarAjustes(@PathVariable Long idToma,
                                                               @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(svc.aplicarAjustes(idToma, body.get("codUsuario")));
    }

    @PostMapping("/{idToma}/anular")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<TomaInventario> anular(@PathVariable Long idToma) {
        return ResponseEntity.ok(svc.anular(idToma));
    }
}

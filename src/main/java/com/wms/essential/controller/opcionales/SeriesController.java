package com.wms.essential.controller.opcionales;

import com.wms.essential.domain.SerieArticulo;
import com.wms.essential.service.opcionales.SeriesService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/series")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','SUP','OPE','OPEI')")
public class SeriesController {

    private final SeriesService svc;

    @GetMapping
    public Page<SerieArticulo> listar(@RequestParam String codAlmacen,
                                       @RequestParam String codProducto,
                                       Pageable pageable) {
        return svc.listar(codAlmacen, codProducto, pageable);
    }

    @GetMapping("/disponibles")
    public List<SerieArticulo> disponibles(@RequestParam String codAlmacen) {
        return svc.listarDisponibles(codAlmacen);
    }

    @GetMapping("/{nroSerie}")
    public ResponseEntity<SerieArticulo> buscar(@PathVariable String nroSerie,
                                                 @RequestParam String codAlmacen) {
        return ResponseEntity.ok(svc.buscar(nroSerie, codAlmacen));
    }

    @PostMapping
    public ResponseEntity<SerieArticulo> ingresar(@RequestBody Map<String, Object> body,
                                                   @AuthenticationPrincipal UserDetails user) {
        SerieArticulo serie = svc.ingresar(
                (String) body.get("codAlmacen"),
                (String) body.get("codProducto"),
                (String) body.get("nroSerie"),
                (String) body.get("codUbicacion"),
                (String) body.get("codLpn"),
                (String) body.get("nroDocumento"),
                (String) body.get("observaciones"),
                user.getUsername()
        );
        return ResponseEntity.ok(serie);
    }

    @PatchMapping("/{nroSerie}/despachar")
    public ResponseEntity<SerieArticulo> despachar(@PathVariable String nroSerie,
                                                    @RequestParam String codAlmacen,
                                                    @RequestParam String nroDocumento) {
        return ResponseEntity.ok(svc.despachar(nroSerie, codAlmacen, nroDocumento));
    }

    @PatchMapping("/{nroSerie}/anular")
    public ResponseEntity<SerieArticulo> anular(@PathVariable String nroSerie,
                                                 @RequestParam String codAlmacen) {
        return ResponseEntity.ok(svc.anular(nroSerie, codAlmacen));
    }

    @DeleteMapping("/{idSerie}")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<Void> eliminar(@PathVariable Long idSerie) {
        svc.eliminar(idSerie);
        return ResponseEntity.noContent().build();
    }
}

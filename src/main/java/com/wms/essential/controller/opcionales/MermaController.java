package com.wms.essential.controller.opcionales;

import com.wms.essential.domain.Merma;
import com.wms.essential.service.opcionales.MermaService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/mermas")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','SUP','OPE','OPEI')")
public class MermaController {

    private final MermaService svc;

    @GetMapping
    public Page<Merma> listar(@RequestParam String codAlmacen, Pageable pageable) {
        return svc.listar(codAlmacen, pageable);
    }

    @GetMapping("/por-fecha")
    public List<Merma> porFecha(@RequestParam String codAlmacen,
                                 @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                                 @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return svc.listarPorFecha(codAlmacen, desde, hasta);
    }

    @PostMapping
    public ResponseEntity<Merma> registrar(@RequestBody Map<String, Object> body,
                                            @AuthenticationPrincipal UserDetails user) {
        Merma merma = svc.registrar(
                (String) body.get("codAlmacen"),
                (String) body.get("codProducto"),
                (String) body.get("codUbicacion"),
                (String) body.get("codLpn"),
                new BigDecimal(body.get("cantidad").toString()),
                (String) body.get("motivo"),
                (String) body.get("observaciones"),
                user.getUsername()
        );
        return ResponseEntity.ok(merma);
    }

    @PatchMapping("/{nroMerma}/anular")
    public ResponseEntity<Merma> anular(@PathVariable String nroMerma,
                                         @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(svc.anular(nroMerma, user.getUsername()));
    }
}

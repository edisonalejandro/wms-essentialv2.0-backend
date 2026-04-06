package com.wms.essential.controller.mantenedores;

import com.wms.essential.domain.Perfil;
import com.wms.essential.repository.PerfilRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/perfiles")
@RequiredArgsConstructor
@Tag(name = "Perfiles", description = "Perfiles de acceso del sistema")
public class PerfilController {

    private final PerfilRepository perfilRepository;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    @Operation(summary = "Listar perfiles activos")
    public ResponseEntity<List<Perfil>> listar() {
        return ResponseEntity.ok(
            perfilRepository.findAll().stream()
                .filter(p -> "A".equals(p.getCodEstado()))
                .toList()
        );
    }
}

package com.wms.essential.controller.mantenedores;

import com.wms.essential.domain.Usuario;
import com.wms.essential.service.mantenedores.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/usuarios")
@RequiredArgsConstructor
@Tag(name = "Usuarios", description = "Gestión de usuarios")
public class UsuarioController {
    private final UsuarioService usuarioService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    @Operation(summary = "Listar usuarios del almacén")
    public ResponseEntity<List<Usuario>> listar(@RequestAttribute("codAlmacen") String codAlmacen) {
        return ResponseEntity.ok(usuarioService.listarPorAlmacen(codAlmacen));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Crear usuario")
    public ResponseEntity<Usuario> crear(
            @RequestAttribute("codAlmacen") String codAlmacen,
            @RequestBody UsuarioService.CrearUsuarioRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.crear(codAlmacen, req));
    }

    @PatchMapping("/{cod}/clave")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Cambiar clave de usuario (admin)")
    public ResponseEntity<Void> cambiarClave(@PathVariable String cod, @RequestBody ClaveRequest req) {
        usuarioService.cambiarClave(cod, req.nuevaClave());
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/mi-clave")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Cambiar propia contraseña")
    public ResponseEntity<Void> cambiarMiClave(
            @RequestAttribute("codUsuario") String codUsuario,
            @RequestBody CambioClaveRequest req) {
        usuarioService.cambiarClavePropia(codUsuario, req.claveActual(), req.nuevaClave());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{cod}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Desactivar usuario")
    public ResponseEntity<Void> desactivar(@PathVariable String cod) {
        usuarioService.desactivar(cod);
        return ResponseEntity.noContent().build();
    }

    public record ClaveRequest(String nuevaClave) {}
    public record CambioClaveRequest(String claveActual, String nuevaClave) {}
}

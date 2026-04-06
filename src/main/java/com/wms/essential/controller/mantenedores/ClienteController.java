package com.wms.essential.controller.mantenedores;

import com.wms.essential.domain.Cliente;
import com.wms.essential.service.mantenedores.ClienteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/clientes")
@RequiredArgsConstructor
@Tag(name = "Clientes", description = "Gestión de clientes")
public class ClienteController {

    private final ClienteService clienteService;

    @Operation(summary = "Listar clientes")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<Page<Cliente>> listar(
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) String estado,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(clienteService.buscar(nombre, estado, pageable));
    }

    @Operation(summary = "Obtener cliente por código")
    @GetMapping("/{cod}")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<Cliente> obtener(@PathVariable String cod) {
        return ResponseEntity.ok(clienteService.obtener(cod));
    }

    @Operation(summary = "Crear cliente")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<Cliente> crear(@RequestBody Cliente cliente) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteService.crear(cliente));
    }

    @Operation(summary = "Actualizar cliente")
    @PutMapping("/{cod}")
    @PreAuthorize("hasAnyRole('ADMIN','SUP')")
    public ResponseEntity<Cliente> actualizar(@PathVariable String cod, @RequestBody Cliente cliente) {
        return ResponseEntity.ok(clienteService.actualizar(cod, cliente));
    }

    @Operation(summary = "Desactivar cliente")
    @DeleteMapping("/{cod}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> desactivar(@PathVariable String cod) {
        clienteService.desactivar(cod);
        return ResponseEntity.noContent().build();
    }
}

package com.wms.essential.controller.opcionales;

import com.wms.essential.domain.Notificacion;
import com.wms.essential.service.opcionales.NotificacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/notificaciones")
@RequiredArgsConstructor
public class NotificacionController {

    private final NotificacionService service;

    /** Lista todas las notificaciones recientes del almacén (máx. últimas 50) */
    @GetMapping
    public List<Notificacion> listar(@RequestParam String codAlmacen) {
        return service.listarRecientes(codAlmacen);
    }

    /** Cantidad de notificaciones no leídas — usado para badge del campana */
    @GetMapping("/no-leidas")
    public Map<String, Long> contarNoLeidas(@RequestParam String codAlmacen) {
        return Map.of("total", service.contarNoLeidas(codAlmacen));
    }

    /** Marca una notificación como leída */
    @PatchMapping("/{id}/leer")
    public ResponseEntity<Notificacion> marcarLeida(@PathVariable Long id) {
        return ResponseEntity.ok(service.marcarLeida(id));
    }

    /** Marca todas las notificaciones del almacén como leídas */
    @PatchMapping("/leer-todas")
    public ResponseEntity<Void> marcarTodasLeidas(@RequestParam String codAlmacen) {
        service.marcarTodasLeidas(codAlmacen);
        return ResponseEntity.noContent().build();
    }
}

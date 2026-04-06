package com.wms.essential.controller.transport;

import com.wms.essential.domain.transport.MovimientoVehiculo;
import com.wms.essential.service.transport.MovimientoVehiculoService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transportes/movimientos")
@RequiredArgsConstructor
public class MovimientoVehiculoController {

    private final MovimientoVehiculoService service;

    @PostMapping("/entrada")
    @ResponseStatus(HttpStatus.CREATED)
    public MovimientoVehiculo registrarEntrada(@RequestBody MovimientoVehiculo mov) {
        return service.registrarEntrada(mov);
    }

    @PostMapping("/salida")
    @ResponseStatus(HttpStatus.CREATED)
    public MovimientoVehiculo registrarSalida(@RequestBody MovimientoVehiculo mov) {
        return service.registrarSalida(mov);
    }

    @GetMapping("/dia")
    public List<MovimientoVehiculo> movimientosDelDia() {
        return service.movimientosDelDia();
    }

    @GetMapping("/vehiculos-en-cd")
    public Map<String, Object> vehiculosEnCD() {
        List<String> patentes = service.vehiculosEnCD();
        return Map.of("total", patentes.size(), "patentes", patentes);
    }

    @GetMapping("/historial")
    public List<MovimientoVehiculo> historial(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant hasta) {
        return service.movimientosPorFecha(desde, hasta);
    }
}

package com.wms.essential.service.transport;

import com.wms.essential.domain.transport.MovimientoVehiculo;
import com.wms.essential.domain.transport.Vehiculo;
import com.wms.essential.exception.WmsException;
import com.wms.essential.repository.transport.ConductorRepository;
import com.wms.essential.repository.transport.MovimientoVehiculoRepository;
import com.wms.essential.repository.transport.VehiculoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MovimientoVehiculoService {

    private final MovimientoVehiculoRepository movRepo;
    private final VehiculoRepository vehiculoRepo;
    private final ConductorRepository conductorRepo;

    @Transactional
    public MovimientoVehiculo registrarEntrada(MovimientoVehiculo mov) {
        String patente = mov.getVehiculo().getPatente().toUpperCase();
        validarVehiculoExiste(patente);

        // Regla de negocio: el vehículo no puede entrar si ya está en el CD
        List<String> enCD = movRepo.findPatenteVehiculosEnCD(inicioDiaActual());
        if (enCD.contains(patente)) {
            throw WmsException.conflict(
                "El vehículo " + patente + " ya se encuentra dentro del CD. Registre su salida primero.");
        }

        mov.getVehiculo().setPatente(patente);
        mov.setTipoMovimiento("ENTRA");
        mov.setFecMovimiento(Instant.now());
        return movRepo.save(mov);
    }

    @Transactional
    public MovimientoVehiculo registrarSalida(MovimientoVehiculo mov) {
        String patente = mov.getVehiculo().getPatente().toUpperCase();
        validarVehiculoExiste(patente);

        // Regla de negocio: debe existir una entrada sin salida hoy
        List<String> enCD = movRepo.findPatenteVehiculosEnCD(inicioDiaActual());
        if (!enCD.contains(patente)) {
            throw WmsException.conflict(
                "El vehículo " + patente + " no tiene entrada registrada hoy o ya salió del CD.");
        }

        mov.getVehiculo().setPatente(patente);
        mov.setTipoMovimiento("SALE");
        mov.setFecMovimiento(Instant.now());
        return movRepo.save(mov);
    }

    public List<MovimientoVehiculo> movimientosDelDia() {
        return movRepo.findByFecMovimientoBetweenOrderByFecMovimientoDesc(
                inicioDiaActual(), Instant.now());
    }

    public List<MovimientoVehiculo> movimientosPorFecha(Instant desde, Instant hasta) {
        return movRepo.findByFecMovimientoBetweenOrderByFecMovimientoDesc(desde, hasta);
    }

    public List<String> vehiculosEnCD() {
        return movRepo.findPatenteVehiculosEnCD(inicioDiaActual());
    }

    private void validarVehiculoExiste(String patente) {
        vehiculoRepo.findById(patente)
                .orElseThrow(() -> WmsException.notFound("Vehiculo", patente));
    }

    private Instant inicioDiaActual() {
        return ZonedDateTime.now(ZoneId.systemDefault())
                .toLocalDate()
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant();
    }
}

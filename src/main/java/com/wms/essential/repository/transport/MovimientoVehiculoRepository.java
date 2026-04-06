package com.wms.essential.repository.transport;

import com.wms.essential.domain.transport.MovimientoVehiculo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface MovimientoVehiculoRepository extends JpaRepository<MovimientoVehiculo, Long> {

    List<MovimientoVehiculo> findByFecMovimientoBetweenOrderByFecMovimientoDesc(Instant desde, Instant hasta);

    @Query("""
        SELECT m FROM MovimientoVehiculo m
        WHERE m.vehiculo.patente = :patente
        AND m.fecMovimiento >= :desde
        ORDER BY m.fecMovimiento DESC
        """)
    List<MovimientoVehiculo> findMovimientosDesdePorPatente(
            @Param("patente") String patente,
            @Param("desde") Instant desde);

    // Vehículos actualmente en el CD: tienen más ENTRAs que SALEs hoy
    @Query("""
        SELECT m.vehiculo.patente FROM MovimientoVehiculo m
        WHERE m.fecMovimiento >= :inicioDia
        GROUP BY m.vehiculo.patente
        HAVING SUM(CASE WHEN m.tipoMovimiento = 'ENTRA' THEN 1 ELSE 0 END)
             > SUM(CASE WHEN m.tipoMovimiento = 'SALE'  THEN 1 ELSE 0 END)
        """)
    List<String> findPatenteVehiculosEnCD(@Param("inicioDia") Instant inicioDia);

    Optional<MovimientoVehiculo> findTopByVehiculoPatenteAndFecMovimientoAfterOrderByFecMovimientoDesc(
            String patente, Instant desde);
}

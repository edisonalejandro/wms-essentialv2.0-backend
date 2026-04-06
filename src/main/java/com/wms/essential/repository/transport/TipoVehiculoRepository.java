package com.wms.essential.repository.transport;

import com.wms.essential.domain.transport.TipoVehiculo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TipoVehiculoRepository extends JpaRepository<TipoVehiculo, Integer> {
    List<TipoVehiculo> findByCodEstadoOrderByNomTipoVehiculoAsc(String codEstado);
}

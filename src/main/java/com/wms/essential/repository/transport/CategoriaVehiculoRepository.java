package com.wms.essential.repository.transport;

import com.wms.essential.domain.transport.CategoriaVehiculo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CategoriaVehiculoRepository extends JpaRepository<CategoriaVehiculo, Integer> {
    List<CategoriaVehiculo> findByCodEstadoOrderByNomCategoriaVehiculoAsc(String codEstado);
}

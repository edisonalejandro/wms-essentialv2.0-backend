package com.wms.essential.repository.transport;

import com.wms.essential.domain.transport.Vehiculo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface VehiculoRepository extends JpaRepository<Vehiculo, String> {
    List<Vehiculo> findByCodEstadoOrderByPatenteAsc(String codEstado);
    List<Vehiculo> findByEmpresaTransportistaCodTransportistaAndCodEstado(Integer codTransportista, String codEstado);
}

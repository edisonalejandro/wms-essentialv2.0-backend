package com.wms.essential.repository.transport;

import com.wms.essential.domain.transport.Conductor;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ConductorRepository extends JpaRepository<Conductor, Integer> {
    List<Conductor> findByCodEstadoOrderByNomConductorAsc(String codEstado);
    List<Conductor> findByEmpresaTransportistaCodTransportistaAndCodEstado(Integer codTransportista, String codEstado);
}

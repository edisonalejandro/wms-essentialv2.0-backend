package com.wms.essential.repository.transport;

import com.wms.essential.domain.transport.EmpresaTransportista;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EmpresaTransportistaRepository extends JpaRepository<EmpresaTransportista, Integer> {
    List<EmpresaTransportista> findByCodEstadoOrderByNomTransportistaAsc(String codEstado);
}

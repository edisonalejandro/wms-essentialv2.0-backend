package com.wms.essential.repository;

import com.wms.essential.domain.OlaDetalle;
import com.wms.essential.domain.OlaDetalleId;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OlaDetalleRepository extends JpaRepository<OlaDetalle, OlaDetalleId> {
    List<OlaDetalle> findByIdOla(Long idOla);
    void deleteByIdOla(Long idOla);
}

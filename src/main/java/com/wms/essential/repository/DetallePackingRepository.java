package com.wms.essential.repository;

import com.wms.essential.domain.DetallePacking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DetallePackingRepository extends JpaRepository<DetallePacking, Long> {
    List<DetallePacking> findByIdBulto(Long idBulto);
    List<DetallePacking> findByNroDocSalidaAndNroLinea(String nroDocSalida, String nroLinea);
    void deleteByIdBulto(Long idBulto);
}

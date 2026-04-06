package com.wms.essential.repository;

import com.wms.essential.domain.DevolucionRecepcion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DevolucionRecepcionRepository extends JpaRepository<DevolucionRecepcion, Long> {
    Optional<DevolucionRecepcion> findByNroDevolucion(String nroDevolucion);
    Page<DevolucionRecepcion> findByCodAlmacenOrderByFechaCreacionDesc(String codAlmacen, Pageable pageable);
    List<DevolucionRecepcion> findByNroDocumentoRcOrderByFechaCreacionDesc(String nroDocumentoRc);
    boolean existsByNroDevolucion(String nroDevolucion);
}

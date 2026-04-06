package com.wms.essential.repository;

import com.wms.essential.domain.DevolucionCliente;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DevolucionClienteRepository extends JpaRepository<DevolucionCliente, Long> {
    Optional<DevolucionCliente> findByNroDevolucion(String nroDevolucion);
    Page<DevolucionCliente> findByCodAlmacenOrderByFechaCreacionDesc(String codAlmacen, Pageable pageable);
    List<DevolucionCliente> findByCodAlmacenAndCodEstadoOrderByFechaCreacionDesc(String codAlmacen, String codEstado);
    boolean existsByNroDevolucion(String nroDevolucion);
    long countByCodAlmacenAndCodEstado(String codAlmacen, String codEstado);
}

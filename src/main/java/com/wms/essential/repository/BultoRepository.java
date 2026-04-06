package com.wms.essential.repository;

import com.wms.essential.domain.Bulto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BultoRepository extends JpaRepository<Bulto, Long> {
    List<Bulto> findByNroDocSalidaOrderByFechaCreacionDesc(String nroDocSalida);
    Optional<Bulto> findByCodBulto(String codBulto);
    boolean existsByNroDocSalidaAndCodEstado(String nroDocSalida, String codEstado);
    long countByNroDocSalidaAndCodEstadoNot(String nroDocSalida, String codEstado);
}

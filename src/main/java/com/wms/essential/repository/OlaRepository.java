package com.wms.essential.repository;

import com.wms.essential.domain.Ola;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface OlaRepository
        extends JpaRepository<Ola, Long>,
                JpaSpecificationExecutor<Ola> {

    Optional<Ola> findByNroOla(String nroOla);
    List<Ola> findByCodAlmacenAndCodEstadoIn(String codAlmacen, List<String> estados);

    /** Obtiene el siguiente número de ola de la secuencia PostgreSQL (thread-safe, atómico). */
    @Query(value = "SELECT NEXTVAL('seq_ola_numero')", nativeQuery = true)
    long nextOlaNumero();
}

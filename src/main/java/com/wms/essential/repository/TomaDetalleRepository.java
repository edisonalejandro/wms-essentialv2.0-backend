package com.wms.essential.repository;

import com.wms.essential.domain.TomaDetalle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TomaDetalleRepository extends JpaRepository<TomaDetalle, Long> {

    List<TomaDetalle> findByIdToma(Long idToma);

    List<TomaDetalle> findByIdTomaAndAjustadoFalse(Long idToma);

    @Query("SELECT d FROM TomaDetalle d WHERE d.idToma = :idToma AND d.cantidadContada IS NOT NULL " +
           "AND d.cantidadContada <> d.cantidadSistema")
    List<TomaDetalle> findDiferencias(@Param("idToma") Long idToma);

    long countByIdTomaAndCantidadContadaIsNull(Long idToma);

    long countByIdToma(Long idToma);
}

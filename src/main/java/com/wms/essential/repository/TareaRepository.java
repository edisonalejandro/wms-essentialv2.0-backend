package com.wms.essential.repository;

import com.wms.essential.domain.Tarea;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TareaRepository extends JpaRepository<Tarea, Long> {

    @Query("SELECT t FROM Tarea t WHERE t.codAlmacen = :almacen AND t.codTarea = :tipo " +
           "AND t.codEstado = 'N' AND t.codUsuario = :usuario " +
           "ORDER BY t.prioridad DESC")
    Optional<Tarea> findPrimeraByUsuario(@Param("almacen") String almacen,
                                          @Param("tipo") String tipo,
                                          @Param("usuario") String usuario);

    @Query("SELECT t FROM Tarea t WHERE t.codAlmacen = :almacen AND t.codTarea = :tipo " +
           "AND t.codEstado = 'N' " +
           "ORDER BY t.prioridad DESC")
    Optional<Tarea> findPrimera(@Param("almacen") String almacen,
                                 @Param("tipo") String tipo);
}

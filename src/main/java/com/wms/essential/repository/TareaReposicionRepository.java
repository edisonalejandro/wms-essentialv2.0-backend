package com.wms.essential.repository;

import com.wms.essential.domain.TareaReposicion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TareaReposicionRepository extends JpaRepository<TareaReposicion, Long> {
    Optional<TareaReposicion> findByNroTarea(String nroTarea);
    List<TareaReposicion> findByCodAlmacenAndCodEstadoOrderByFechaCreacionAsc(String codAlmacen, String codEstado);
    List<TareaReposicion> findByCodAlmacenOrderByFechaCreacionDesc(String codAlmacen);
    boolean existsByCodAlmacenAndCodProductoAndCodUbicacionDestinoAndCodEstadoIn(
            String codAlmacen, String codProducto, String codUbicacionDestino, List<String> estados);
    long countByCodAlmacenAndCodEstado(String codAlmacen, String codEstado);
}

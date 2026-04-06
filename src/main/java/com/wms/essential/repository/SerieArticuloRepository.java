package com.wms.essential.repository;

import com.wms.essential.domain.SerieArticulo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SerieArticuloRepository extends JpaRepository<SerieArticulo, Long> {
    Optional<SerieArticulo> findByNroSerieAndCodAlmacen(String nroSerie, String codAlmacen);
    Page<SerieArticulo> findByCodAlmacenAndCodProductoOrderByFechaCreacionDesc(String codAlmacen, String codProducto, Pageable pageable);
    List<SerieArticulo> findByCodAlmacenAndCodEstadoOrderByFechaIngresoDesc(String codAlmacen, String codEstado);
    boolean existsByNroSerieAndCodAlmacen(String nroSerie, String codAlmacen);
}

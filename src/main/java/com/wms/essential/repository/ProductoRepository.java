package com.wms.essential.repository;

import com.wms.essential.domain.Producto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductoRepository extends JpaRepository<Producto, String> {

    @Query("SELECT p FROM Producto p WHERE " +
           "(:descripcion IS NULL OR LOWER(p.descripcion) LIKE LOWER(CONCAT('%', :descripcion, '%'))) AND " +
           "(:estado IS NULL OR p.codEstado = :estado)")
    Page<Producto> buscar(@Param("descripcion") String descripcion,
                          @Param("estado") String estado,
                          Pageable pageable);
}

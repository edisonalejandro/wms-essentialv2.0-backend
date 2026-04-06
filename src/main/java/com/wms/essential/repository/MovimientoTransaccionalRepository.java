package com.wms.essential.repository;

import com.wms.essential.domain.MovimientoTransaccional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface MovimientoTransaccionalRepository extends JpaRepository<MovimientoTransaccional, Long> {

    @Query("""
        SELECT m FROM MovimientoTransaccional m
        WHERE m.codAlmacen = :codAlmacen
          AND m.codProducto = :codProducto
          AND m.fechaTransaccion >= :desde
          AND m.fechaTransaccion <= :hasta
        ORDER BY m.fechaTransaccion ASC, m.idMovimiento ASC
        """)
    List<MovimientoTransaccional> findKardex(
        @Param("codAlmacen") String codAlmacen,
        @Param("codProducto") String codProducto,
        @Param("desde") Instant desde,
        @Param("hasta") Instant hasta
    );
}
package com.wms.essential.repository;

import com.wms.essential.domain.StockMinimo;
import com.wms.essential.domain.StockMinimoId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface StockMinimoRepository extends JpaRepository<StockMinimo, StockMinimoId> {
    List<StockMinimo> findByCodAlmacen(String codAlmacen);
    List<StockMinimo> findByCodProducto(String codProducto);

    @Query("SELECT s FROM StockMinimo s WHERE s.codAlmacen = :codAlmacen AND s.cantidadMinima > 0")
    List<StockMinimo> findConStockMinimo(@Param("codAlmacen") String codAlmacen);
}

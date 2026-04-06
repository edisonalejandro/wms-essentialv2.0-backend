package com.wms.essential.repository;

import com.wms.essential.domain.InventarioAlmacen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface InventarioAlmacenRepository extends JpaRepository<InventarioAlmacen, Long> {

    List<InventarioAlmacen> findByCodAlmacenAndCodUbicacion(String codAlmacen, String codUbicacion);

    List<InventarioAlmacen> findByCodAlmacenAndCodProducto(String codAlmacen, String codProducto);

    /** FIFO: stock disponible de un producto ordenado por fecha de ingreso (más antiguo primero). */
    List<InventarioAlmacen> findByCodAlmacenAndCodProductoAndCodEstadoOrderByFechaIngresoAsc(
            String codAlmacen, String codProducto, String codEstado);

    /**
     * FEFO/FIFO: stock disponible de un producto ordenado por:
     *   1. fecha_vencimiento ASC NULLS LAST  (FEFO — vence antes, sale antes)
     *   2. fecha_ingreso ASC                 (FIFO — entró antes, sale antes)
     * Usar esta query al asignar stock en picking.
     */
    @Query("SELECT i FROM InventarioAlmacen i " +
           "WHERE i.codAlmacen = :almacen AND i.codProducto = :producto AND i.codEstado = 'D' " +
           "AND i.cantidadDisponible > 0 " +
           "ORDER BY i.fechaVencimiento ASC NULLS LAST, i.fechaIngreso ASC")
    List<InventarioAlmacen> findStockFefo(@Param("almacen") String almacen,
                                          @Param("producto") String producto);

    @Query("SELECT i FROM InventarioAlmacen i WHERE i.codAlmacen = :almacen " +
           "AND i.codUbicacion = :ubicacion AND i.codProducto = :producto " +
           "AND (:lpn IS NULL AND i.codLpn IS NULL OR i.codLpn = :lpn)")
    Optional<InventarioAlmacen> findByUbicacionProductoLpn(@Param("almacen") String almacen,
                                                            @Param("ubicacion") String ubicacion,
                                                            @Param("producto") String producto,
                                                            @Param("lpn") String lpn);

    List<InventarioAlmacen> findByCodAlmacenAndCodLpn(String codAlmacen, String codLpn);

    /** Cross-dock: encuentra stock por almacén, LPN y producto (sin conocer ubicación). */
    Optional<InventarioAlmacen> findFirstByCodAlmacenAndCodLpnAndCodProducto(
            String codAlmacen, String codLpn, String codProducto);
    @Query("SELECT COALESCE(SUM(i.cantidadDisponible), 0) FROM InventarioAlmacen i " +
           "WHERE i.codAlmacen = :almacen AND i.codProducto = :producto AND i.codEstado = 'D'")
    BigDecimal sumStockDisponible(@Param("almacen") String almacen, @Param("producto") String producto);

    /** Stock físico total = disponible + reservado (para comparar contra stock mínimo). */
    @Query("SELECT COALESCE(SUM(i.cantidadDisponible + i.cantidadReservada), 0) FROM InventarioAlmacen i " +
           "WHERE i.codAlmacen = :almacen AND i.codProducto = :producto AND i.codEstado = 'D'")
    BigDecimal sumStockTotal(@Param("almacen") String almacen, @Param("producto") String producto);

    /** Capacidad: total de unidades (disponible + reservada) en una ubicación específica. */
    @Query("SELECT COALESCE(SUM(i.cantidadDisponible + i.cantidadReservada), 0) FROM InventarioAlmacen i " +
           "WHERE i.codAlmacen = :almacen AND i.codUbicacion = :ubicacion")
    BigDecimal sumStockPorUbicacion(@Param("almacen") String almacen, @Param("ubicacion") String ubicacion);

    @Query("SELECT i FROM InventarioAlmacen i WHERE i.codAlmacen = :almacen " +
           "AND i.codProducto LIKE %:filtro% AND i.cantidadDisponible > 0 " +
           "ORDER BY i.codProducto, i.codUbicacion")
    List<InventarioAlmacen> buscarStockPorProducto(@Param("almacen") String almacen,
                                                    @Param("filtro") String filtro);

    /** Stock de un producto en ubicaciones de tipo bulk (SS, RR) para proponer origen de reposición. */
    @Query(value = "SELECT i.* FROM inventario_almacen i " +
           "JOIN ubicacion_fisica u ON u.cod_ubicacion = i.cod_ubicacion " +
           "WHERE i.cod_almacen = :almacen AND i.cod_producto = :producto " +
           "AND u.tipo_ubicacion IN ('SS','RR') AND i.cantidad_disponible > 0 " +
           "ORDER BY i.fecha_vencimiento ASC NULLS LAST, i.fecha_ingreso ASC",
           nativeQuery = true)
    List<InventarioAlmacen> findStockBulkFefo(@Param("almacen") String almacen,
                                               @Param("producto") String producto);

    /** Stock de un producto en ubicaciones de picking (PP, SM) para detectar reposición necesaria. */
    @Query(value = "SELECT i.* FROM inventario_almacen i " +
           "JOIN ubicacion_fisica u ON u.cod_ubicacion = i.cod_ubicacion " +
           "WHERE i.cod_almacen = :almacen AND i.cod_producto = :producto " +
           "AND u.tipo_ubicacion IN ('PP','SM') " +
           "ORDER BY i.cantidad_disponible ASC",
           nativeQuery = true)
    List<InventarioAlmacen> findStockPickingSlots(@Param("almacen") String almacen,
                                                   @Param("producto") String producto);
}

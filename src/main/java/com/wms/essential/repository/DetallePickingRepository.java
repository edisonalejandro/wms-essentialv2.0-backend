package com.wms.essential.repository;

import com.wms.essential.domain.DetallePicking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface DetallePickingRepository extends JpaRepository<DetallePicking, Long> {
    List<DetallePicking> findByNroDocumentoAndCodAlmacen(String nroDocumento, String codAlmacen);
    List<DetallePicking> findByNroDocumentoAndCodAlmacenAndCodEstado(String nroDocumento, String codAlmacen, String codEstado);
    Optional<DetallePicking> findFirstByNroDocumentoAndCodAlmacenAndCodEstadoOrderByIdPickingAsc(
            String nroDocumento, String codAlmacen, String codEstado);
    long countByNroDocumento(String nroDocumento);

    /** Trazabilidad: todos los registros de picking con un lote dado. */
    List<DetallePicking> findByLoteIgnoreCase(String lote);

    /** Trazabilidad: registros de un lote filtrados por almacén. */
    List<DetallePicking> findByLoteIgnoreCaseAndCodAlmacen(String lote, String codAlmacen);

    /**
     * Productividad por operador: líneas completadas en un rango de fechas.
     * Retorna: [codUsuario, totalLineas, totalPickeado, tiempoTotalMin]
     */
    @Query(value = """
        SELECT dp.cod_usuario,
               COUNT(*)                                                          AS total_lineas,
               SUM(dp.cantidad_pickeada)                                         AS total_pickeado,
               COALESCE(SUM(EXTRACT(EPOCH FROM (dp.fecha_fin - dp.fecha_inicio)) / 60.0), 0) AS tiempo_total_min
        FROM detalle_picking dp
        WHERE dp.cod_almacen   = :codAlmacen
          AND dp.cod_estado    = 'C'
          AND dp.fecha_fin    >= :desde
          AND dp.fecha_fin    <= :hasta
          AND dp.cod_usuario  IS NOT NULL
        GROUP BY dp.cod_usuario
        ORDER BY total_lineas DESC
        """, nativeQuery = true)
    List<Object[]> productividadPorOperador(@Param("codAlmacen") String codAlmacen,
                                             @Param("desde") LocalDateTime desde,
                                             @Param("hasta") LocalDateTime hasta);
}

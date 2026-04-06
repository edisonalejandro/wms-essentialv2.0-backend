package com.wms.essential.service.kpi;

import com.wms.essential.dto.kpi.DashboardResumenDTO;
import com.wms.essential.dto.kpi.KpiOperadorDTO;
import com.wms.essential.dto.kpi.MovimientoMensualDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class KpiService {

    private final JdbcTemplate jdbc;

    // ─────────────────────────────────────────────
    //  RECEPCIONES
    // ─────────────────────────────────────────────
    public List<KpiOperadorDTO> kpiRecepciones(String codAlmacen, LocalDate desde, LocalDate hasta) {
        String sql = """
            SELECT
                de.cod_usuario,
                u.nom_usuario,
                COUNT(DISTINCT de.nro_documento)       AS total_documentos,
                COUNT(det.nro_linea)                   AS total_lineas,
                COALESCE(SUM(det.cantidad_recibida),0) AS total_unidades
            FROM documento_entrada de
            LEFT JOIN detalle_entrada det ON de.nro_documento = det.nro_documento
            LEFT JOIN usuario u ON de.cod_usuario = u.cod_usuario
            WHERE de.cod_almacen = ?
              AND de.cod_estado = 'RC'
              AND de.fecha_recepcion::date BETWEEN ? AND ?
            GROUP BY de.cod_usuario, u.nom_usuario
            ORDER BY total_documentos DESC
            """;
        return jdbc.query(sql,
                (rs, i) -> buildKpiOperadorDTO(rs.getString("cod_usuario"),
                        rs.getString("nom_usuario"),
                        rs.getLong("total_documentos"),
                        rs.getLong("total_lineas"),
                        rs.getBigDecimal("total_unidades")),
                codAlmacen, desde, hasta);
    }

    // ─────────────────────────────────────────────
    //  PICKING
    // ─────────────────────────────────────────────
    public List<KpiOperadorDTO> kpiPicking(String codAlmacen, LocalDate desde, LocalDate hasta) {
        String sql = """
            SELECT
                o.cod_operador                         AS cod_usuario,
                u.nom_usuario,
                COUNT(DISTINCT o.id_ola)               AS total_documentos,
                COUNT(dp.id_picking)                   AS total_lineas,
                COALESCE(SUM(dp.cantidad_pickeada),0)  AS total_unidades
            FROM ola o
            LEFT JOIN detalle_picking dp ON o.id_ola = dp.id_ola
            LEFT JOIN usuario u ON o.cod_operador = u.cod_usuario
            WHERE o.cod_almacen = ?
              AND o.cod_estado = 'CE'
              AND o.fecha_fin::date BETWEEN ? AND ?
            GROUP BY o.cod_operador, u.nom_usuario
            ORDER BY total_documentos DESC
            """;
        return jdbc.query(sql,
                (rs, i) -> buildKpiOperadorDTO(rs.getString("cod_usuario"),
                        rs.getString("nom_usuario"),
                        rs.getLong("total_documentos"),
                        rs.getLong("total_lineas"),
                        rs.getBigDecimal("total_unidades")),
                codAlmacen, desde, hasta);
    }

    // ─────────────────────────────────────────────
    //  PACKING / DESPACHO
    // ─────────────────────────────────────────────
    public List<KpiOperadorDTO> kpiPacking(String codAlmacen, LocalDate desde, LocalDate hasta) {
        String sql = """
            SELECT
                ds.cod_usuario,
                u.nom_usuario,
                COUNT(DISTINCT ds.nro_documento)          AS total_documentos,
                COUNT(DISTINCT b.id_bulto)                AS total_lineas,
                COALESCE(SUM(dp.cantidad_empacada), 0)    AS total_unidades
            FROM documento_salida ds
            LEFT JOIN bulto b ON b.nro_doc_salida = ds.nro_documento
            LEFT JOIN detalle_packing dp ON dp.id_bulto = b.id_bulto
            LEFT JOIN usuario u ON ds.cod_usuario = u.cod_usuario
            WHERE ds.cod_almacen = ?
              AND ds.cod_estado = 'DE'
              AND ds.fecha_despacho::date BETWEEN ? AND ?
            GROUP BY ds.cod_usuario, u.nom_usuario
            ORDER BY total_documentos DESC
            """;
        return jdbc.query(sql,
                (rs, i) -> buildKpiOperadorDTO(rs.getString("cod_usuario"),
                        rs.getString("nom_usuario"),
                        rs.getLong("total_documentos"),
                        rs.getLong("total_lineas"),
                        rs.getBigDecimal("total_unidades")),
                codAlmacen, desde, hasta);
    }

    // ─────────────────────────────────────────────
    //  ALMACENAJE (transacción 301)
    // ─────────────────────────────────────────────
    public List<KpiOperadorDTO> kpiAlmacenaje(String codAlmacen, LocalDate desde, LocalDate hasta) {
        String sql = """
            SELECT
                mt.cod_usuario,
                u.nom_usuario,
                COUNT(DISTINCT mt.nro_documento)    AS total_documentos,
                COUNT(mt.id_movimiento)             AS total_lineas,
                COALESCE(SUM(mt.cantidad), 0)       AS total_unidades
            FROM movimiento_transaccional mt
            LEFT JOIN usuario u ON mt.cod_usuario = u.cod_usuario
            WHERE mt.cod_almacen = ?
              AND mt.sis_transaccion = 301
              AND mt.fecha_transaccion::date BETWEEN ? AND ?
            GROUP BY mt.cod_usuario, u.nom_usuario
            ORDER BY total_lineas DESC
            """;
        return jdbc.query(sql,
                (rs, i) -> buildKpiOperadorDTO(rs.getString("cod_usuario"),
                        rs.getString("nom_usuario"),
                        rs.getLong("total_documentos"),
                        rs.getLong("total_lineas"),
                        rs.getBigDecimal("total_unidades")),
                codAlmacen, desde, hasta);
    }

    // ─────────────────────────────────────────────
    //  MOVIMIENTO MENSUAL
    // ─────────────────────────────────────────────
    public List<MovimientoMensualDTO> movimientoMensual(String codAlmacen, int anio) {
        String sql = """
            SELECT
                EXTRACT(YEAR  FROM mt.fecha_transaccion)::int AS anio,
                EXTRACT(MONTH FROM mt.fecha_transaccion)::int AS mes,
                mt.cod_producto,
                p.descripcion AS nombre_producto,
                COALESCE(SUM(CASE WHEN mt.sis_transaccion IN (100,301) THEN mt.cantidad ELSE 0 END), 0) AS total_entradas,
                COALESCE(SUM(CASE WHEN mt.sis_transaccion = 600 THEN mt.cantidad ELSE 0 END), 0)        AS total_salidas,
                COALESCE(SUM(CASE WHEN mt.sis_transaccion = 400 THEN mt.cantidad ELSE 0 END), 0)        AS total_ajustes
            FROM movimiento_transaccional mt
            LEFT JOIN producto p ON mt.cod_producto = p.cod_producto
            WHERE mt.cod_almacen = ?
              AND EXTRACT(YEAR FROM mt.fecha_transaccion) = ?
              AND mt.cod_producto IS NOT NULL
            GROUP BY anio, mes, mt.cod_producto, p.descripcion
            ORDER BY anio, mes, mt.cod_producto
            """;
        return jdbc.query(sql,
                (rs, i) -> new MovimientoMensualDTO(
                        rs.getInt("anio"),
                        rs.getInt("mes"),
                        rs.getString("cod_producto"),
                        rs.getString("nombre_producto"),
                        rs.getBigDecimal("total_entradas"),
                        rs.getBigDecimal("total_salidas"),
                        rs.getBigDecimal("total_ajustes")),
                codAlmacen, anio);
    }

    // ─────────────────────────────────────────────
    //  DASHBOARD RESUMEN (hoy / semana / mes)
    // ─────────────────────────────────────────────
    public DashboardResumenDTO dashboardResumen(String codAlmacen) {
        LocalDate hoy = LocalDate.now();
        LocalDate inicioSemana = hoy.minusDays(hoy.getDayOfWeek().getValue() - 1);
        LocalDate inicioMes = hoy.withDayOfMonth(1);

        String sqlRecepciones = """
            SELECT
                COUNT(DISTINCT CASE WHEN fecha_recepcion::date = ? THEN nro_documento END) AS hoy,
                COUNT(DISTINCT CASE WHEN fecha_recepcion::date >= ? THEN nro_documento END) AS semana,
                COUNT(DISTINCT CASE WHEN fecha_recepcion::date >= ? THEN nro_documento END) AS mes,
                COUNT(det.nro_linea) FILTER (WHERE de.fecha_recepcion::date = ?) AS lineas_hoy
            FROM documento_entrada de
            LEFT JOIN detalle_entrada det ON de.nro_documento = det.nro_documento
            WHERE de.cod_almacen = ? AND de.cod_estado = 'RC'
            """;
        var recRow = jdbc.queryForMap(sqlRecepciones, hoy, inicioSemana, inicioMes, hoy, codAlmacen);

        String sqlOlas = """
            SELECT
                COUNT(CASE WHEN fecha_fin::date = ? THEN 1 END) AS hoy,
                COUNT(CASE WHEN fecha_fin::date >= ? THEN 1 END) AS semana,
                COUNT(dp.id_picking) FILTER (WHERE o.fecha_fin::date = ?) AS lineas_hoy
            FROM ola o
            LEFT JOIN detalle_picking dp ON o.id_ola = dp.id_ola
            WHERE o.cod_almacen = ? AND o.cod_estado = 'CE'
            """;
        var olasRow = jdbc.queryForMap(sqlOlas, hoy, inicioSemana, hoy, codAlmacen);

        String sqlDespacho = """
            SELECT
                COUNT(DISTINCT CASE WHEN fecha_despacho::date = ? THEN ds.nro_documento END) AS docs_hoy,
                COUNT(DISTINCT CASE WHEN fecha_despacho::date >= ? THEN ds.nro_documento END) AS docs_semana,
                COUNT(DISTINCT CASE WHEN fecha_despacho::date = ? THEN b.id_bulto END) AS bultos_hoy
            FROM documento_salida ds
            LEFT JOIN bulto b ON b.nro_doc_salida = ds.nro_documento
            WHERE ds.cod_almacen = ? AND ds.cod_estado = 'DE'
            """;
        var despachoRow = jdbc.queryForMap(sqlDespacho, hoy, inicioSemana, hoy, codAlmacen);

        String sqlStock = """
            SELECT COUNT(DISTINCT sm.cod_producto)
            FROM stock_minimo sm
            WHERE sm.cod_almacen = ?
              AND sm.cantidad_minima > 0
              AND COALESCE((
                  SELECT SUM(ia.cantidad_disponible + ia.cantidad_reservada)
                  FROM inventario_almacen ia
                  WHERE ia.cod_almacen = sm.cod_almacen
                    AND ia.cod_producto = sm.cod_producto
              ), 0) < sm.cantidad_minima
            """;
        long alertas = jdbc.queryForObject(sqlStock, Long.class, codAlmacen);

        String sqlMovHoy = """
            SELECT
                COALESCE(SUM(CASE WHEN sis_transaccion IN (100,301) THEN cantidad ELSE 0 END), 0) AS ingresos,
                COALESCE(SUM(CASE WHEN sis_transaccion = 600             THEN cantidad ELSE 0 END), 0) AS salidas
            FROM movimiento_transaccional
            WHERE cod_almacen = ? AND fecha_transaccion::date = ?
            """;
        var movRow = jdbc.queryForMap(sqlMovHoy, codAlmacen, hoy);

        return new DashboardResumenDTO(
                toLong(recRow.get("hoy")),
                toLong(recRow.get("semana")),
                toLong(recRow.get("mes")),
                toLong(recRow.get("lineas_hoy")),
                toLong(olasRow.get("hoy")),
                toLong(olasRow.get("semana")),
                toLong(olasRow.get("lineas_hoy")),
                toLong(despachoRow.get("docs_hoy")),
                toLong(despachoRow.get("docs_semana")),
                toLong(despachoRow.get("bultos_hoy")),
                alertas,
                toBigDecimal(movRow.get("ingresos")),
                toBigDecimal(movRow.get("salidas"))
        );
    }

    // ─────────────────────────────────────────────
    //  Helpers
    // ─────────────────────────────────────────────
    private KpiOperadorDTO buildKpiOperadorDTO(String cod, String nombre, long docs, long lineas, BigDecimal qty) {
        double prom = docs > 0 ? (double) lineas / docs : 0;
        return new KpiOperadorDTO(cod, nombre, docs, lineas, qty, prom);
    }

    private long toLong(Object val) {
        if (val == null) return 0L;
        if (val instanceof Long l) return l;
        if (val instanceof Number n) return n.longValue();
        return 0L;
    }

    private BigDecimal toBigDecimal(Object val) {
        if (val == null) return BigDecimal.ZERO;
        if (val instanceof BigDecimal bd) return bd;
        if (val instanceof Number n) return new BigDecimal(n.toString());
        return BigDecimal.ZERO;
    }

    // ─────────────────────────────────────────────
    //  PICKING EN CURSO (tiempo real)
    // ─────────────────────────────────────────────
    public record OlaActivaDTO(
        Long    idOla,
        String  nroOla,
        String  codEstado,
        String  descripcionEstado,
        String  codOperador,
        String  nomOperador,
        long    totalLineas,
        long    lineasPickeadas,
        int     porcentajeAvance,
        String  fechaInicio
    ) {}

    public List<OlaActivaDTO> pickingActivo(String codAlmacen) {
        String sql = """
            SELECT
                o.id_ola,
                o.nro_ola,
                o.cod_estado,
                o.cod_operador,
                u.nom_usuario,
                o.fecha_inicio,
                COUNT(dp.id_picking)                                             AS total_lineas,
                COUNT(dp.id_picking) FILTER (WHERE dp.cod_estado IN ('PK','EP')) AS lineas_pickeadas
            FROM ola o
            LEFT JOIN detalle_picking dp ON o.id_ola = dp.id_ola
            LEFT JOIN usuario u ON o.cod_operador = u.cod_usuario
            WHERE o.cod_almacen = ?
              AND o.cod_estado IN ('PE','EP')
            GROUP BY o.id_ola, o.nro_ola, o.cod_estado, o.cod_operador, u.nom_usuario, o.fecha_inicio
            ORDER BY o.fecha_inicio DESC NULLS LAST
            """;

        return jdbc.query(sql, (rs, i) -> {
            long total = toLong(rs.getObject("total_lineas"));
            long pickeadas = toLong(rs.getObject("lineas_pickeadas"));
            int pct = total > 0 ? (int) Math.round((pickeadas * 100.0) / total) : 0;
            String estado = rs.getString("cod_estado");
            String descEstado = switch (estado) {
                case "PE" -> "Pendiente";
                case "EP" -> "En Picking";
                case "PK" -> "Picking Completo";
                default   -> estado;
            };
            return new OlaActivaDTO(
                rs.getLong("id_ola"),
                rs.getString("nro_ola"),
                estado,
                descEstado,
                rs.getString("cod_operador"),
                rs.getString("nom_usuario"),
                total,
                pickeadas,
                pct,
                rs.getString("fecha_inicio")
            );
        }, codAlmacen);
    }
}

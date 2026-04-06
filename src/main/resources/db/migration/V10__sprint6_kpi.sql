-- Sprint 6: Índices de rendimiento para queries KPI
-- Las consultas KPI acceden frecuentemente por almacén + fecha + usuario

CREATE INDEX IF NOT EXISTS idx_doc_entrada_kpi
    ON documento_entrada(cod_almacen, cod_usuario, fecha_recepcion)
    WHERE cod_estado = 'RC';

CREATE INDEX IF NOT EXISTS idx_ola_kpi
    ON ola(cod_almacen, cod_operador, fecha_fin)
    WHERE cod_estado = 'CE';

CREATE INDEX IF NOT EXISTS idx_mov_transaccional_kpi
    ON movimiento_transaccional(cod_almacen, sis_transaccion, fecha_transaccion, cod_usuario);

CREATE INDEX IF NOT EXISTS idx_doc_salida_kpi
    ON documento_salida(cod_almacen, cod_usuario, fecha_despacho)
    WHERE cod_estado = 'DE';

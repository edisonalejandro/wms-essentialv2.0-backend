-- A7: Timestamps en detalle_picking para medir productividad de operadores
ALTER TABLE detalle_picking
    ADD COLUMN fecha_inicio TIMESTAMP,
    ADD COLUMN fecha_fin    TIMESTAMP;

-- Índice para consultas de productividad por rango de fechas
CREATE INDEX idx_picking_fechas ON detalle_picking(cod_almacen, fecha_fin)
    WHERE fecha_fin IS NOT NULL;

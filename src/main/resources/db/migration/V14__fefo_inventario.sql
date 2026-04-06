-- ============================================================
-- V14: FEFO/FIFO — lote y fecha de vencimiento en inventario (M3 LOGISTICS-AUDIT)
-- ============================================================
-- Agrega lote y fecha_vencimiento a inventario_almacen para permitir:
--   FEFO = First Expired First Out (productos con fecha de vencimiento)
--   FIFO = First In First Out     (productos sin fecha de vencimiento, por fecha_ingreso)
--
-- Flujo:
--   Recepción RF → captura lote + fecha_vencimiento → persiste en inventario_almacen
--   liberarParaPicking  → ordena por fecha_vencimiento ASC NULLS LAST, fecha_ingreso ASC

ALTER TABLE inventario_almacen
    ADD COLUMN IF NOT EXISTS lote              VARCHAR(50),
    ADD COLUMN IF NOT EXISTS fecha_vencimiento DATE;

CREATE INDEX IF NOT EXISTS idx_inventario_fefo
    ON inventario_almacen (cod_almacen, cod_producto, fecha_vencimiento ASC NULLS LAST, fecha_ingreso ASC);

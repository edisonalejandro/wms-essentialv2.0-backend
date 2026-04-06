-- ============================================================
-- V6 — Sprint 3: Picking y Olas
-- ============================================================

-- Agregar columna cod_almacen a documento_salida (usada por el API de búsqueda con almacén)
-- Ya existe. Solo agregamos índices y columnas faltantes.

-- Columnas adicionales en detalle_salida
ALTER TABLE detalle_salida ADD COLUMN IF NOT EXISTS lote              VARCHAR(50);
ALTER TABLE detalle_salida ADD COLUMN IF NOT EXISTS lote_destino      VARCHAR(50);
ALTER TABLE detalle_salida ADD COLUMN IF NOT EXISTS cod_operador      VARCHAR(20);
ALTER TABLE detalle_salida ADD COLUMN IF NOT EXISTS observaciones     VARCHAR(200);

-- Columnas adicionales en ola
ALTER TABLE ola ADD COLUMN IF NOT EXISTS tipo_ola       VARCHAR(10) DEFAULT 'NORMAL';
ALTER TABLE ola ADD COLUMN IF NOT EXISTS prioridad      INTEGER     DEFAULT 5;
ALTER TABLE ola ADD COLUMN IF NOT EXISTS fecha_inicio   TIMESTAMP;
ALTER TABLE ola ADD COLUMN IF NOT EXISTS fecha_fin      TIMESTAMP;
ALTER TABLE ola ADD COLUMN IF NOT EXISTS cod_operador   VARCHAR(20);

-- Índices de búsqueda
CREATE INDEX IF NOT EXISTS idx_documento_salida_almacen_estado
    ON documento_salida(cod_almacen, cod_estado);

CREATE INDEX IF NOT EXISTS idx_documento_salida_cliente
    ON documento_salida(cod_cliente);

CREATE INDEX IF NOT EXISTS idx_detalle_salida_nro_doc
    ON detalle_salida(nro_documento);

CREATE INDEX IF NOT EXISTS idx_ola_almacen_estado
    ON ola(cod_almacen, cod_estado);

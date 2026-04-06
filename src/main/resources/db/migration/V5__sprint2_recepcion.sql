-- ============================================================
-- V5 — Sprint 2: Recepción de Mercadería
-- ============================================================

-- Agregar campos de trazabilidad al detalle de entrada
ALTER TABLE detalle_entrada ADD COLUMN IF NOT EXISTS lote              VARCHAR(50);
ALTER TABLE detalle_entrada ADD COLUMN IF NOT EXISTS fecha_vencimiento DATE;
ALTER TABLE detalle_entrada ADD COLUMN IF NOT EXISTS observaciones     VARCHAR(200);

-- Índices para búsqueda eficiente
CREATE INDEX IF NOT EXISTS idx_documento_entrada_almacen_estado
    ON documento_entrada(cod_almacen, cod_estado);

CREATE INDEX IF NOT EXISTS idx_documento_entrada_proveedor
    ON documento_entrada(cod_proveedor);

CREATE INDEX IF NOT EXISTS idx_detalle_entrada_nro_doc
    ON detalle_entrada(nro_documento);

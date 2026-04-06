-- ============================================================
-- V8 - Sprint 4: Packing y Despacho
-- ============================================================

-- Agregar peso_total a bulto (útil para logística)
ALTER TABLE bulto ADD COLUMN IF NOT EXISTS peso_total DECIMAL(10,3);

-- Agregar asignación de transporte a documento_salida
ALTER TABLE documento_salida
    ADD COLUMN IF NOT EXISTS cod_transportista INTEGER REFERENCES empresa_transportista(cod_transportista),
    ADD COLUMN IF NOT EXISTS patente_vehiculo   VARCHAR(20) REFERENCES vehiculo(patente);

-- Índices para consultas frecuentes
CREATE INDEX IF NOT EXISTS idx_bulto_nro_doc ON bulto(nro_doc_salida);
CREATE INDEX IF NOT EXISTS idx_detalle_packing_bulto ON detalle_packing(id_bulto);
CREATE INDEX IF NOT EXISTS idx_doc_salida_estado_almacen ON documento_salida(cod_estado, cod_almacen);

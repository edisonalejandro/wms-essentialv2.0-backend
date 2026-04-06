-- V19: Cross-Docking
-- Registra operaciones de cross-dock: bienes que van directo de recepción
-- a despacho sin pasar por almacenamiento.

CREATE TABLE IF NOT EXISTS cross_dock (
    id_cross_dock    BIGSERIAL       PRIMARY KEY,
    nro_doc_entrada  VARCHAR(20)     NOT NULL,
    nro_linea_ent    VARCHAR(4)      NOT NULL,
    nro_doc_salida   VARCHAR(20)     NOT NULL,
    nro_linea_sal    VARCHAR(4)      NOT NULL,
    cod_almacen      VARCHAR(10)     NOT NULL,
    cod_producto     VARCHAR(30)     NOT NULL,
    cantidad         DECIMAL(12,3)   NOT NULL,
    cod_ubicacion    VARCHAR(20),
    cod_lpn          VARCHAR(30),
    lote             VARCHAR(50),
    cod_usuario      VARCHAR(20),
    fecha_operacion  TIMESTAMP       NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_cross_dock_entrada  ON cross_dock (nro_doc_entrada);
CREATE INDEX IF NOT EXISTS idx_cross_dock_salida   ON cross_dock (nro_doc_salida);
CREATE INDEX IF NOT EXISTS idx_cross_dock_producto ON cross_dock (cod_almacen, cod_producto);

COMMENT ON TABLE cross_dock IS
    'Auditoría de operaciones cross-dock: mercadería que va de recepción directamente a picking/despacho.';

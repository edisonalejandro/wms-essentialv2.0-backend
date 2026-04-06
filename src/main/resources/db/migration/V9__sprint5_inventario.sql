-- ============================================================
-- V9 - Sprint 5: Inventario y Conteos Cíclicos
-- ============================================================

-- Toma de inventario (cabecera)
CREATE TABLE toma_inventario (
    id_toma         BIGSERIAL       PRIMARY KEY,
    cod_almacen     VARCHAR(10)     NOT NULL REFERENCES almacen(cod_almacen),
    descripcion     VARCHAR(200),
    -- AB=Abierta, EP=En Proceso, CE=Cerrada, AN=Anulada
    cod_estado      VARCHAR(5)      NOT NULL DEFAULT 'AB'
                    CHECK (cod_estado IN ('AB','EP','CE','AN')),
    cod_usuario     VARCHAR(20)     NOT NULL REFERENCES usuario(cod_usuario),
    fecha_creacion  TIMESTAMP       NOT NULL DEFAULT NOW(),
    fecha_cierre    TIMESTAMP
);

-- Detalle de toma: ubicaciones/productos asignados al conteo
CREATE TABLE toma_detalle (
    id_toma_detalle BIGSERIAL       PRIMARY KEY,
    id_toma         BIGINT          NOT NULL REFERENCES toma_inventario(id_toma),
    cod_almacen     VARCHAR(10)     NOT NULL REFERENCES almacen(cod_almacen),
    cod_ubicacion   VARCHAR(20)     NOT NULL REFERENCES ubicacion_fisica(cod_ubicacion),
    cod_producto    VARCHAR(30)     NOT NULL REFERENCES producto(cod_producto),
    cod_lpn         VARCHAR(30)     REFERENCES lpn(cod_lpn),
    cantidad_sistema    DECIMAL(12,3) NOT NULL DEFAULT 0,
    cantidad_contada    DECIMAL(12,3),
    diferencia          DECIMAL(12,3) GENERATED ALWAYS AS (cantidad_contada - cantidad_sistema) STORED,
    ajustado            BOOLEAN     NOT NULL DEFAULT FALSE,
    cod_usuario_conteo  VARCHAR(20) REFERENCES usuario(cod_usuario),
    fecha_conteo        TIMESTAMP
);

-- Índices
CREATE INDEX IF NOT EXISTS idx_toma_inventario_almacen  ON toma_inventario(cod_almacen, cod_estado);
CREATE INDEX IF NOT EXISTS idx_toma_detalle_toma        ON toma_detalle(id_toma);
CREATE INDEX IF NOT EXISTS idx_toma_detalle_ubicacion   ON toma_detalle(cod_almacen, cod_ubicacion);

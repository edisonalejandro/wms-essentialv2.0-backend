-- Sprint 7: Módulos Opcionales — Mermas, Devoluciones, Series

-- ─────────────────────────────────────────────
--  MERMAS
-- ─────────────────────────────────────────────
CREATE TABLE merma (
    id_merma          BIGSERIAL PRIMARY KEY,
    nro_merma         VARCHAR(20)  NOT NULL UNIQUE,
    cod_almacen       VARCHAR(10)  NOT NULL REFERENCES almacen(cod_almacen),
    cod_producto      VARCHAR(30)  NOT NULL REFERENCES producto(cod_producto),
    cod_ubicacion     VARCHAR(20)  REFERENCES ubicacion_fisica(cod_ubicacion),
    cod_lpn           VARCHAR(30),
    cantidad          NUMERIC(12,3) NOT NULL CHECK (cantidad > 0),
    motivo            VARCHAR(200) NOT NULL,
    cod_estado        VARCHAR(1)   NOT NULL DEFAULT 'P'  CHECK (cod_estado IN ('P','A')),
    cod_usuario       VARCHAR(20)  NOT NULL REFERENCES usuario(cod_usuario),
    observaciones     TEXT,
    fecha_merma       DATE         NOT NULL DEFAULT CURRENT_DATE,
    fecha_creacion    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX idx_merma_almacen ON merma(cod_almacen, fecha_merma);

-- ─────────────────────────────────────────────
--  DEVOLUCIONES A PROVEEDOR
-- ─────────────────────────────────────────────
CREATE TABLE devolucion_recepcion (
    id_devolucion     BIGSERIAL PRIMARY KEY,
    nro_devolucion    VARCHAR(20)  NOT NULL UNIQUE,
    nro_documento_rc  VARCHAR(20)  NOT NULL REFERENCES documento_entrada(nro_documento),
    cod_almacen       VARCHAR(10)  NOT NULL REFERENCES almacen(cod_almacen),
    cod_producto      VARCHAR(30)  NOT NULL REFERENCES producto(cod_producto),
    cod_ubicacion     VARCHAR(20)  REFERENCES ubicacion_fisica(cod_ubicacion),
    cantidad          NUMERIC(12,3) NOT NULL CHECK (cantidad > 0),
    motivo            VARCHAR(200) NOT NULL,
    cod_estado        VARCHAR(1)   NOT NULL DEFAULT 'P' CHECK (cod_estado IN ('P','A')),
    cod_usuario       VARCHAR(20)  NOT NULL REFERENCES usuario(cod_usuario),
    observaciones     TEXT,
    fecha_devolucion  DATE         NOT NULL DEFAULT CURRENT_DATE,
    fecha_creacion    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX idx_devolucion_almacen ON devolucion_recepcion(cod_almacen, fecha_devolucion);
CREATE INDEX idx_devolucion_doc     ON devolucion_recepcion(nro_documento_rc);

-- ─────────────────────────────────────────────
--  SERIES / NÚMERO DE SERIE
-- ─────────────────────────────────────────────
CREATE TABLE serie_articulo (
    id_serie          BIGSERIAL PRIMARY KEY,
    nro_serie         VARCHAR(50)  NOT NULL,
    cod_almacen       VARCHAR(10)  NOT NULL REFERENCES almacen(cod_almacen),
    cod_producto      VARCHAR(30)  NOT NULL REFERENCES producto(cod_producto),
    cod_ubicacion     VARCHAR(20)  REFERENCES ubicacion_fisica(cod_ubicacion),
    cod_lpn           VARCHAR(30),
    nro_documento     VARCHAR(20),
    cod_estado        VARCHAR(2)   NOT NULL DEFAULT 'DI' CHECK (cod_estado IN ('DI','RE','DS')),
    cod_usuario       VARCHAR(20)  REFERENCES usuario(cod_usuario),
    fecha_ingreso     DATE         NOT NULL DEFAULT CURRENT_DATE,
    fecha_egreso      DATE,
    observaciones     VARCHAR(200),
    fecha_creacion    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    UNIQUE (nro_serie, cod_almacen)
);

CREATE INDEX idx_serie_almacen_prod ON serie_articulo(cod_almacen, cod_producto);
CREATE INDEX idx_serie_nro          ON serie_articulo(nro_serie);

COMMENT ON COLUMN serie_articulo.cod_estado IS 'DI=Disponible, RE=Reservado, DS=Despachado';

-- ============================================================
-- V4 — Sprint 1: Mantenedores Base
-- ============================================================

-- Familias de artículos (ej: Electrónica, Ropa, Alimentos)
CREATE TABLE familia_articulo (
    cod_familia     VARCHAR(20)  PRIMARY KEY,
    nom_familia     VARCHAR(100) NOT NULL,
    descripcion     VARCHAR(200),
    cod_estado      VARCHAR(1)   NOT NULL DEFAULT 'A' CHECK (cod_estado IN ('A','I'))
);

-- Clases de artículos (sub-clasificación dentro de una familia)
CREATE TABLE clase_articulo (
    cod_clase       VARCHAR(20)  PRIMARY KEY,
    nom_clase       VARCHAR(100) NOT NULL,
    cod_familia     VARCHAR(20)  REFERENCES familia_articulo(cod_familia),
    descripcion     VARCHAR(200),
    cod_estado      VARCHAR(1)   NOT NULL DEFAULT 'A' CHECK (cod_estado IN ('A','I'))
);

-- Relación artículo ↔ clase (un artículo puede tener una clase asignada)
ALTER TABLE producto ADD COLUMN IF NOT EXISTS cod_clase  VARCHAR(20) REFERENCES clase_articulo(cod_clase);
ALTER TABLE producto ADD COLUMN IF NOT EXISTS cod_familia VARCHAR(20) REFERENCES familia_articulo(cod_familia);

-- Códigos de barra por producto (un SKU puede tener varios barcodes)
CREATE TABLE codigo_barra (
    id_codigo_barra BIGSERIAL    PRIMARY KEY,
    cod_producto    VARCHAR(30)  NOT NULL REFERENCES producto(cod_producto),
    codigo          VARCHAR(100) NOT NULL,
    tipo            VARCHAR(20)  NOT NULL DEFAULT 'EAN13',  -- EAN13, EAN8, CODE128, QR, etc.
    es_principal    BOOLEAN      NOT NULL DEFAULT FALSE,
    cod_estado      VARCHAR(1)   NOT NULL DEFAULT 'A' CHECK (cod_estado IN ('A','I')),
    UNIQUE (cod_producto, codigo)
);

CREATE INDEX idx_codigo_barra_codigo ON codigo_barra(codigo);

-- Stock mínimo por producto (para alertas de reposición)
CREATE TABLE stock_minimo (
    cod_producto    VARCHAR(30)  NOT NULL REFERENCES producto(cod_producto),
    cod_almacen     VARCHAR(10)  NOT NULL REFERENCES almacen(cod_almacen),
    cantidad_minima DECIMAL(12,3) NOT NULL DEFAULT 0,
    cantidad_optima DECIMAL(12,3),
    PRIMARY KEY (cod_producto, cod_almacen)
);

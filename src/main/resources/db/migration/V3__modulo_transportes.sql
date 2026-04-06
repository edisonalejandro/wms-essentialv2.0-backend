-- ============================================================
-- V3 — Módulo de Transportes (Control de Portería)
-- ============================================================

-- Tipos de vehículo (Camión, Furgón, etc.)
CREATE TABLE tipo_vehiculo (
    cod_tipo_vehiculo   SERIAL PRIMARY KEY,
    nom_tipo_vehiculo   VARCHAR(50)  NOT NULL,
    cod_estado          VARCHAR(1)   NOT NULL DEFAULT 'A'
);

-- Categorías de vehículo (Refrigerado, Seco, Peligroso, etc.)
CREATE TABLE categoria_vehiculo (
    cod_categoria_vehiculo  SERIAL PRIMARY KEY,
    nom_categoria_vehiculo  VARCHAR(50)  NOT NULL,
    cod_estado              VARCHAR(1)   NOT NULL DEFAULT 'A'
);

-- Empresas transportistas
CREATE TABLE empresa_transportista (
    cod_transportista   SERIAL PRIMARY KEY,
    nom_transportista   VARCHAR(100) NOT NULL,
    rut_transportista   VARCHAR(20),
    telefono            VARCHAR(20),
    correo              VARCHAR(100),
    cod_estado          VARCHAR(1)   NOT NULL DEFAULT 'A'
);

-- Conductores (pueden estar asociados a una empresa transportista)
CREATE TABLE conductor (
    cod_conductor       SERIAL PRIMARY KEY,
    nom_conductor       VARCHAR(100) NOT NULL,
    rut_conductor       VARCHAR(20),
    licencia            VARCHAR(20),
    cod_transportista   INTEGER REFERENCES empresa_transportista(cod_transportista),
    cod_estado          VARCHAR(1)   NOT NULL DEFAULT 'A'
);

-- Vehículos (patente es la clave natural del VB6 CodTransporte)
CREATE TABLE vehiculo (
    patente             VARCHAR(20)  PRIMARY KEY,
    cod_tipo_vehiculo   INTEGER      NOT NULL REFERENCES tipo_vehiculo(cod_tipo_vehiculo),
    cod_categoria       INTEGER      NOT NULL REFERENCES categoria_vehiculo(cod_categoria_vehiculo),
    cod_transportista   INTEGER      NOT NULL REFERENCES empresa_transportista(cod_transportista),
    anno                INTEGER,
    marca               VARCHAR(50),
    cod_estado          VARCHAR(1)   NOT NULL DEFAULT 'A'
);

-- Movimientos de portería (ENTRA / SALE)
CREATE TABLE movimiento_vehiculo (
    id_movimiento       BIGSERIAL    PRIMARY KEY,
    patente             VARCHAR(20)  NOT NULL REFERENCES vehiculo(patente),
    cod_conductor       INTEGER      NOT NULL REFERENCES conductor(cod_conductor),
    tipo_movimiento     VARCHAR(5)   NOT NULL CHECK (tipo_movimiento IN ('ENTRA','SALE')),
    viene_cargado       BOOLEAN      NOT NULL DEFAULT FALSE,
    nro_documento       VARCHAR(50),
    cod_portero         VARCHAR(20)  NOT NULL REFERENCES usuario(cod_usuario),
    fec_movimiento      TIMESTAMP    NOT NULL DEFAULT NOW(),
    observacion         VARCHAR(200)
);

CREATE INDEX idx_movimiento_vehiculo_patente   ON movimiento_vehiculo(patente);
CREATE INDEX idx_movimiento_vehiculo_fec       ON movimiento_vehiculo(fec_movimiento);

-- ============================================================
-- Datos semilla
-- ============================================================

INSERT INTO tipo_vehiculo (nom_tipo_vehiculo, cod_estado) VALUES
    ('Camión',          'A'),
    ('Camioneta',       'A'),
    ('Furgón',          'A'),
    ('Semi-remolque',   'A'),
    ('Minibús',         'A')
ON CONFLICT DO NOTHING;

INSERT INTO categoria_vehiculo (nom_categoria_vehiculo, cod_estado) VALUES
    ('Seco',            'A'),
    ('Refrigerado',     'A'),
    ('Congelado',       'A'),
    ('Peligroso',       'A'),
    ('General',         'A')
ON CONFLICT DO NOTHING;

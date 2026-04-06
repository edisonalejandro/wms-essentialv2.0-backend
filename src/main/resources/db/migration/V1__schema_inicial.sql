-- ============================================================
--  Essential WMS – DDL PostgreSQL
--  Versión: 1.0
-- ============================================================

CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- ============================================================
-- CATÁLOGOS BASE
-- ============================================================

CREATE TABLE almacen (
    cod_almacen     VARCHAR(10)  PRIMARY KEY,
    nom_almacen     VARCHAR(100) NOT NULL,
    direccion       VARCHAR(200),
    cod_estado      VARCHAR(1)      NOT NULL DEFAULT 'A' CHECK (cod_estado IN ('A','I')),
    fecha_creacion  TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE TABLE perfil (
    cod_perfil      VARCHAR(10)  PRIMARY KEY,
    nom_perfil      VARCHAR(50)  NOT NULL,
    tipo_acceso     VARCHAR(5)   NOT NULL CHECK (tipo_acceso IN ('ADMIN','SUP','OPE','OPEI')),
    cod_estado      VARCHAR(1)      NOT NULL DEFAULT 'A' CHECK (cod_estado IN ('A','I'))
);

CREATE TABLE usuario (
    cod_usuario         VARCHAR(20)  PRIMARY KEY,
    nom_usuario         VARCHAR(100) NOT NULL,
    password_hash       VARCHAR(255) NOT NULL,
    cod_almacen         VARCHAR(10)  NOT NULL REFERENCES almacen(cod_almacen),
    cod_perfil          VARCHAR(10)  NOT NULL REFERENCES perfil(cod_perfil),
    cod_estado          VARCHAR(1)      NOT NULL DEFAULT 'A' CHECK (cod_estado IN ('A','I')),
    fecha_creacion      TIMESTAMP    NOT NULL DEFAULT NOW(),
    ultimo_acceso       TIMESTAMP
);

CREATE TABLE perfil_modulo (
    cod_perfil      VARCHAR(10)  NOT NULL REFERENCES perfil(cod_perfil),
    cod_modulo      VARCHAR(50)  NOT NULL,
    activo          BOOLEAN      NOT NULL DEFAULT TRUE,
    PRIMARY KEY (cod_perfil, cod_modulo)
);

-- ============================================================
-- MAESTROS
-- ============================================================

CREATE TABLE proveedor (
    cod_proveedor   VARCHAR(20)  PRIMARY KEY,
    nom_proveedor   VARCHAR(100) NOT NULL,
    direccion       VARCHAR(200),
    telefono        VARCHAR(20),
    email           VARCHAR(100),
    cod_estado      VARCHAR(1)      NOT NULL DEFAULT 'A' CHECK (cod_estado IN ('A','I'))
);

CREATE TABLE cliente (
    cod_cliente     VARCHAR(20)  PRIMARY KEY,
    nom_cliente     VARCHAR(100) NOT NULL,
    direccion       VARCHAR(200),
    telefono        VARCHAR(20),
    email           VARCHAR(100),
    cod_estado      VARCHAR(1)      NOT NULL DEFAULT 'A' CHECK (cod_estado IN ('A','I'))
);

CREATE TABLE producto (
    cod_producto    VARCHAR(30)  PRIMARY KEY,
    descripcion     VARCHAR(200) NOT NULL,
    unidad_medida   VARCHAR(10)  NOT NULL DEFAULT 'UNI',
    peso            DECIMAL(10,3),
    volumen         DECIMAL(10,3),
    rotacion        VARCHAR(1)      CHECK (rotacion IN ('A','M','B')),
    cod_estado      VARCHAR(1)      NOT NULL DEFAULT 'A' CHECK (cod_estado IN ('A','I')),
    fecha_creacion  TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE TABLE configuracion_producto (
    cod_producto            VARCHAR(30) NOT NULL REFERENCES producto(cod_producto),
    cod_almacen             VARCHAR(10) NOT NULL REFERENCES almacen(cod_almacen),
    zona_almacenaje         VARCHAR(10),
    stock_minimo_picking    INTEGER     NOT NULL DEFAULT 0,
    stock_maximo_picking    INTEGER,
    tipo_lpn                VARCHAR(1)     NOT NULL DEFAULT 'M' CHECK (tipo_lpn IN ('S','M')),
    PRIMARY KEY (cod_producto, cod_almacen)
);

CREATE TABLE zona (
    cod_zona        VARCHAR(10)  PRIMARY KEY,
    cod_almacen     VARCHAR(10)  NOT NULL REFERENCES almacen(cod_almacen),
    nom_zona        VARCHAR(50)  NOT NULL,
    tipo_zona       VARCHAR(10)  NOT NULL CHECK (tipo_zona IN ('STOCK','RECEP','DESP','MAQUINA','PICKING','RESERVA')),
    cod_estado      VARCHAR(1)      NOT NULL DEFAULT 'A' CHECK (cod_estado IN ('A','I'))
);

CREATE TABLE ubicacion_fisica (
    cod_ubicacion   VARCHAR(20)  PRIMARY KEY,
    cod_almacen     VARCHAR(10)  NOT NULL REFERENCES almacen(cod_almacen),
    cod_zona        VARCHAR(10)  REFERENCES zona(cod_zona),
    -- R=Recepción, SS=Stock Simple, SM=Stock Multi, MA=Máquina, PP=Picking, RR=Reserva, DE=Despacho
    tipo_ubicacion  VARCHAR(2)      NOT NULL CHECK (tipo_ubicacion IN ('R','SS','SM','MA','PP','RR','DE')),
    calle           VARCHAR(5),
    hilera          VARCHAR(5),
    columna         VARCHAR(5),
    nivel           VARCHAR(5),
    secuencia_orden INTEGER      NOT NULL DEFAULT 0,
    cod_estado      VARCHAR(1)      NOT NULL DEFAULT 'A' CHECK (cod_estado IN ('A','I'))
);

CREATE TABLE tipo_ajuste (
    cod_ajuste      VARCHAR(10)  PRIMARY KEY,
    descripcion     VARCHAR(100) NOT NULL,
    tipo_movimiento VARCHAR(1)      NOT NULL CHECK (tipo_movimiento IN ('E','S'))
);

CREATE TABLE tipo_razon (
    cod_razon       VARCHAR(10)  PRIMARY KEY,
    descripcion     VARCHAR(100) NOT NULL,
    cod_ajuste      VARCHAR(10)  REFERENCES tipo_ajuste(cod_ajuste)
);

CREATE TABLE parametro (
    cod_parametro   VARCHAR(50)  NOT NULL,
    cod_almacen     VARCHAR(10)  NOT NULL DEFAULT '',
    valor           VARCHAR(200) NOT NULL,
    descripcion     VARCHAR(200),
    PRIMARY KEY (cod_parametro, cod_almacen)
);

CREATE TABLE tipo_tarea (
    cod_tarea       VARCHAR(5)   PRIMARY KEY,
    nom_tarea       VARCHAR(100) NOT NULL,
    cod_estado      VARCHAR(1)   NOT NULL DEFAULT 'A' CHECK (cod_estado IN ('A','I'))
);

INSERT INTO tipo_tarea (cod_tarea, nom_tarea) VALUES
    ('100', 'Conteo por Ubicación'),
    ('101', 'Conteo por Producto'),
    ('200', 'Picking por Pedido'),
    ('210', 'Picking por Ola'),
    ('300', 'Packing'),
    ('301', 'Almacenamiento LPN'),
    ('400', 'Despacho'),
    ('500', 'Reposición');

-- ============================================================
-- INVENTARIO
-- ============================================================

CREATE TABLE lpn (
    cod_lpn             VARCHAR(30)  PRIMARY KEY,
    cod_almacen         VARCHAR(10)  NOT NULL REFERENCES almacen(cod_almacen),
    cod_ubicacion       VARCHAR(20)  NOT NULL REFERENCES ubicacion_fisica(cod_ubicacion),
    tipo_lpn            VARCHAR(1)      NOT NULL CHECK (tipo_lpn IN ('S','M')),
    -- D=Disponible, N=No Disponible (en máquina), R=Retenido
    cod_estado          VARCHAR(1)      NOT NULL DEFAULT 'D' CHECK (cod_estado IN ('D','N','R')),
    fecha_creacion      TIMESTAMP    NOT NULL DEFAULT NOW(),
    fecha_modificacion  TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE TABLE detalle_lpn (
    cod_almacen         VARCHAR(10)  NOT NULL REFERENCES almacen(cod_almacen),
    cod_lpn             VARCHAR(30)  NOT NULL REFERENCES lpn(cod_lpn),
    cod_producto        VARCHAR(30)  NOT NULL REFERENCES producto(cod_producto),
    cantidad            DECIMAL(12,3) NOT NULL DEFAULT 0,
    cod_estado          VARCHAR(1)      NOT NULL DEFAULT 'D' CHECK (cod_estado IN ('D','N','R')),
    fecha_vencimiento   DATE,
    nro_lote            VARCHAR(30),
    PRIMARY KEY (cod_almacen, cod_lpn, cod_producto)
);

CREATE TABLE inventario_almacen (
    id_inventario       BIGSERIAL    PRIMARY KEY,
    cod_almacen         VARCHAR(10)  NOT NULL REFERENCES almacen(cod_almacen),
    cod_ubicacion       VARCHAR(20)  NOT NULL REFERENCES ubicacion_fisica(cod_ubicacion),
    cod_producto        VARCHAR(30)  NOT NULL REFERENCES producto(cod_producto),
    cod_lpn             VARCHAR(30)  REFERENCES lpn(cod_lpn),
    cantidad_disponible DECIMAL(12,3) NOT NULL DEFAULT 0,
    -- D=Disponible, N=No Disponible, R=Retenido
    cod_estado          VARCHAR(1)      NOT NULL DEFAULT 'D' CHECK (cod_estado IN ('D','N','R')),
    fecha_ingreso       TIMESTAMP    NOT NULL DEFAULT NOW(),
    fecha_modificacion  TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- ============================================================
-- DOCUMENTOS DE ENTRADA
-- ============================================================

CREATE TABLE documento_entrada (
    nro_documento       VARCHAR(20)  PRIMARY KEY,
    cod_almacen         VARCHAR(10)  NOT NULL REFERENCES almacen(cod_almacen),
    -- CO=Compra, DE=Devolución, TR=Traspaso
    tipo_documento      VARCHAR(5)   NOT NULL CHECK (tipo_documento IN ('CO','DE','TR')),
    cod_proveedor       VARCHAR(20)  REFERENCES proveedor(cod_proveedor),
    nro_doc_origen      VARCHAR(20),
    fecha_emision       DATE         NOT NULL,
    fecha_recepcion     TIMESTAMP,
    -- PE=Pendiente, ER=En Recepción, RC=Recibido Completo, CE=Cerrado
    cod_estado          VARCHAR(5)      NOT NULL DEFAULT 'PE' CHECK (cod_estado IN ('PE','ER','RC','CE')),
    cod_usuario         VARCHAR(20)  REFERENCES usuario(cod_usuario),
    observaciones       TEXT,
    fecha_creacion      TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE TABLE detalle_entrada (
    nro_documento       VARCHAR(20)  NOT NULL REFERENCES documento_entrada(nro_documento),
    nro_linea           VARCHAR(4)   NOT NULL,
    cod_producto        VARCHAR(30)  NOT NULL REFERENCES producto(cod_producto),
    cantidad_solicitada DECIMAL(12,3) NOT NULL,
    cantidad_recibida   DECIMAL(12,3) NOT NULL DEFAULT 0,
    cod_estado          VARCHAR(5)      NOT NULL DEFAULT 'PE' CHECK (cod_estado IN ('PE','RC','CE')),
    PRIMARY KEY (nro_documento, nro_linea)
);

-- ============================================================
-- DOCUMENTOS DE SALIDA
-- ============================================================

CREATE TABLE documento_salida (
    nro_documento       VARCHAR(20)  PRIMARY KEY,
    cod_almacen         VARCHAR(10)  NOT NULL REFERENCES almacen(cod_almacen),
    -- NO=Normal, EX=Express, TR=Traspaso, DV=Devolución, VV=Venta Verde
    tipo_documento      VARCHAR(5)   NOT NULL CHECK (tipo_documento IN ('NO','EX','TR','DV','VV')),
    cod_cliente         VARCHAR(20)  REFERENCES cliente(cod_cliente),
    fecha_emision       DATE         NOT NULL,
    fecha_despacho      TIMESTAMP,
    nro_guia            VARCHAR(50),
    -- PE=Pendiente, LI=Liberado, EP=En Picking, PC=Picking Completo,
    -- EE=En Packing, EM=Empacado, ED=En Despacho, DE=Despachado, CE=Cerrado
    cod_estado          VARCHAR(5)      NOT NULL DEFAULT 'PE'
                        CHECK (cod_estado IN ('PE','LI','EP','PC','EE','EM','ED','DE','CE')),
    cod_usuario         VARCHAR(20)  REFERENCES usuario(cod_usuario),
    observaciones       TEXT,
    fecha_creacion      TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE TABLE detalle_salida (
    nro_documento           VARCHAR(20)   NOT NULL REFERENCES documento_salida(nro_documento),
    nro_linea               VARCHAR(4)    NOT NULL,
    cod_producto            VARCHAR(30)   NOT NULL REFERENCES producto(cod_producto),
    cantidad_solicitada     DECIMAL(12,3) NOT NULL,
    cantidad_pickeada       DECIMAL(12,3) NOT NULL DEFAULT 0,
    cantidad_empacada       DECIMAL(12,3) NOT NULL DEFAULT 0,
    cantidad_despachada     DECIMAL(12,3) NOT NULL DEFAULT 0,
    cod_estado              VARCHAR(5)       NOT NULL DEFAULT 'PE' CHECK (cod_estado IN ('PE','PC','EP','DE')),
    PRIMARY KEY (nro_documento, nro_linea)
);

-- ============================================================
-- TAREAS
-- ============================================================

CREATE TABLE tarea (
    id_tarea            BIGSERIAL    PRIMARY KEY,
    cod_almacen         VARCHAR(10)  NOT NULL REFERENCES almacen(cod_almacen),
    cod_tarea           VARCHAR(5)   NOT NULL REFERENCES tipo_tarea(cod_tarea),
    nro_referencia      VARCHAR(20),
    prioridad           INTEGER      NOT NULL DEFAULT 5,
    cod_usuario         VARCHAR(20)  REFERENCES usuario(cod_usuario),
    -- N=Nueva, A=Asignada, C=Completada, SN=Sin Stock
    cod_estado          VARCHAR(5)   NOT NULL DEFAULT 'N' CHECK (cod_estado IN ('N','A','C','SN')),
    fecha_creacion      TIMESTAMP    NOT NULL DEFAULT NOW(),
    fecha_asignacion    TIMESTAMP,
    fecha_completado    TIMESTAMP
);

CREATE TABLE detalle_picking (
    id_picking          BIGSERIAL    PRIMARY KEY,
    id_tarea            BIGINT       NOT NULL REFERENCES tarea(id_tarea),
    cod_almacen         VARCHAR(10)  NOT NULL REFERENCES almacen(cod_almacen),
    nro_doc_salida      VARCHAR(20)  NOT NULL REFERENCES documento_salida(nro_documento),
    nro_linea           VARCHAR(4)   NOT NULL,
    cod_ubicacion       VARCHAR(20)  NOT NULL REFERENCES ubicacion_fisica(cod_ubicacion),
    cod_lpn             VARCHAR(30)  REFERENCES lpn(cod_lpn),
    cod_producto        VARCHAR(30)  NOT NULL REFERENCES producto(cod_producto),
    cantidad_asignada   DECIMAL(12,3) NOT NULL,
    cantidad_pickeada   DECIMAL(12,3) NOT NULL DEFAULT 0,
    secuencia_orden     INTEGER      NOT NULL DEFAULT 0,
    cod_estado          VARCHAR(10)  NOT NULL DEFAULT 'PENDIENTE'
                        CHECK (cod_estado IN ('PENDIENTE','PICKEADO','SINSTOCK'))
);

-- ============================================================
-- OLA DE PICKING
-- ============================================================

CREATE TABLE ola (
    id_ola              BIGSERIAL    PRIMARY KEY,
    nro_ola             VARCHAR(20)  NOT NULL UNIQUE,
    cod_almacen         VARCHAR(10)  NOT NULL REFERENCES almacen(cod_almacen),
    cod_estado          VARCHAR(5)      NOT NULL DEFAULT 'PE' CHECK (cod_estado IN ('PE','EP','PC')),
    fecha_creacion      TIMESTAMP    NOT NULL DEFAULT NOW(),
    cod_usuario_creador VARCHAR(20)  REFERENCES usuario(cod_usuario)
);

CREATE TABLE ola_detalle (
    id_ola          BIGINT      NOT NULL REFERENCES ola(id_ola),
    nro_doc_salida  VARCHAR(20) NOT NULL REFERENCES documento_salida(nro_documento),
    PRIMARY KEY (id_ola, nro_doc_salida)
);

CREATE TABLE detalle_picking_ola (
    id_picking_ola      BIGSERIAL    PRIMARY KEY,
    id_tarea            BIGINT       NOT NULL REFERENCES tarea(id_tarea),
    id_ola              BIGINT       NOT NULL REFERENCES ola(id_ola),
    cod_almacen         VARCHAR(10)  NOT NULL REFERENCES almacen(cod_almacen),
    cod_ubicacion       VARCHAR(20)  NOT NULL REFERENCES ubicacion_fisica(cod_ubicacion),
    cod_lpn             VARCHAR(30)  REFERENCES lpn(cod_lpn),
    cod_producto        VARCHAR(30)  NOT NULL REFERENCES producto(cod_producto),
    cantidad_consolidada DECIMAL(12,3) NOT NULL,
    cantidad_pickeada   DECIMAL(12,3) NOT NULL DEFAULT 0,
    secuencia_orden     INTEGER      NOT NULL DEFAULT 0,
    cod_estado          VARCHAR(10)  NOT NULL DEFAULT 'PENDIENTE'
                        CHECK (cod_estado IN ('PENDIENTE','PICKEADO','SINSTOCK'))
);

-- ============================================================
-- PACKING Y DESPACHO
-- ============================================================

CREATE TABLE bulto (
    id_bulto        BIGSERIAL    PRIMARY KEY,
    cod_bulto       VARCHAR(30)  NOT NULL UNIQUE,
    nro_doc_salida  VARCHAR(20)  NOT NULL REFERENCES documento_salida(nro_documento),
    cod_almacen     VARCHAR(10)  NOT NULL REFERENCES almacen(cod_almacen),
    -- A=Abierto, C=Cerrado, D=Despachado
    cod_estado      VARCHAR(1)      NOT NULL DEFAULT 'A' CHECK (cod_estado IN ('A','C','D')),
    fecha_creacion  TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE TABLE detalle_packing (
    id_detalle_packing  BIGSERIAL    PRIMARY KEY,
    id_bulto            BIGINT       NOT NULL REFERENCES bulto(id_bulto),
    nro_doc_salida      VARCHAR(20)  NOT NULL REFERENCES documento_salida(nro_documento),
    nro_linea           VARCHAR(4)   NOT NULL,
    cod_producto        VARCHAR(30)  NOT NULL REFERENCES producto(cod_producto),
    cantidad_empacada   DECIMAL(12,3) NOT NULL
);

-- ============================================================
-- CONTEOS CÍCLICOS
-- ============================================================

CREATE TABLE conteo_detalle (
    id_conteo           BIGSERIAL    PRIMARY KEY,
    id_tarea            BIGINT       NOT NULL REFERENCES tarea(id_tarea),
    cod_almacen         VARCHAR(10)  NOT NULL REFERENCES almacen(cod_almacen),
    cod_ubicacion       VARCHAR(20)  NOT NULL REFERENCES ubicacion_fisica(cod_ubicacion),
    cod_producto        VARCHAR(30)  NOT NULL REFERENCES producto(cod_producto),
    cod_lpn             VARCHAR(30)  REFERENCES lpn(cod_lpn),
    cantidad_sistema    DECIMAL(12,3) NOT NULL,
    cantidad_contada    DECIMAL(12,3) NOT NULL,
    diferencia          DECIMAL(12,3) GENERATED ALWAYS AS (cantidad_contada - cantidad_sistema) STORED,
    cod_usuario         VARCHAR(20)  NOT NULL REFERENCES usuario(cod_usuario),
    fecha_conteo        TIMESTAMP    NOT NULL DEFAULT NOW(),
    ajustado            BOOLEAN      NOT NULL DEFAULT FALSE
);

-- ============================================================
-- MOVIMIENTOS TRANSACCIONALES
-- ============================================================

CREATE TABLE movimiento_transaccional (
    id_movimiento       BIGSERIAL    PRIMARY KEY,
    cod_almacen         VARCHAR(10)  NOT NULL REFERENCES almacen(cod_almacen),
    -- 100=Ingreso Compra      110=Ingreso Traspaso    120=Ingreso Devolución
    -- 200=Carga Máquina       301=Almacenamiento LPN  302=Reubicación Producto
    -- 400=Ajuste              500=Reposición
    -- 600=Picking Pedido      610=Picking Ola         620=Despacho Traspaso
    -- 650=Packing             660=Despacho
    -- 700=Ret.LPN  710=Lib.LPN  720=Ret.Ubic  730=Lib.Ubic  740=Ret.Prod  750=Lib.Prod
    -- 800=Conteo Cíclico
    sis_transaccion     INTEGER      NOT NULL,
    cod_ubicacion       VARCHAR(20),
    cod_ubicacion2      VARCHAR(20),
    cod_producto        VARCHAR(30)  REFERENCES producto(cod_producto),
    cod_lpn             VARCHAR(30),
    nro_documento       VARCHAR(20),
    nro_linea           VARCHAR(4),
    cantidad            DECIMAL(12,3),
    cantidad2           DECIMAL(12,3),
    cod_usuario         VARCHAR(20)  NOT NULL REFERENCES usuario(cod_usuario),
    cod_maquina         VARCHAR(20),
    cod_dispositivo     VARCHAR(50),
    fecha_transaccion   TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- ============================================================
-- ÍNDICES
-- ============================================================

CREATE INDEX idx_inventario_almacen_ubicacion ON inventario_almacen (cod_almacen, cod_ubicacion);
CREATE INDEX idx_inventario_almacen_producto  ON inventario_almacen (cod_almacen, cod_producto);
CREATE INDEX idx_inventario_estado            ON inventario_almacen (cod_estado);
CREATE INDEX idx_lpn_almacen_ubicacion        ON lpn (cod_almacen, cod_ubicacion);
CREATE INDEX idx_lpn_estado                   ON lpn (cod_estado);
CREATE INDEX idx_detalle_lpn_producto         ON detalle_lpn (cod_producto);
CREATE INDEX idx_doc_entrada_almacen_estado   ON documento_entrada (cod_almacen, cod_estado);
CREATE INDEX idx_doc_salida_almacen_estado    ON documento_salida  (cod_almacen, cod_estado);
CREATE INDEX idx_tarea_almacen_tipo_estado    ON tarea (cod_almacen, cod_tarea, cod_estado);
CREATE INDEX idx_tarea_usuario                ON tarea (cod_usuario);
CREATE INDEX idx_picking_tarea                ON detalle_picking (id_tarea);
CREATE INDEX idx_picking_estado               ON detalle_picking (cod_estado);
CREATE INDEX idx_picking_orden                ON detalle_picking (secuencia_orden);
CREATE INDEX idx_picking_ola_tarea            ON detalle_picking_ola (id_tarea);
CREATE INDEX idx_movimiento_almacen_fecha     ON movimiento_transaccional (cod_almacen, fecha_transaccion);
CREATE INDEX idx_movimiento_producto          ON movimiento_transaccional (cod_producto);
CREATE INDEX idx_movimiento_transaccion       ON movimiento_transaccional (sis_transaccion);
CREATE INDEX idx_ubicacion_almacen_tipo       ON ubicacion_fisica (cod_almacen, tipo_ubicacion);

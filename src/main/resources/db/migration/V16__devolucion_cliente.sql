-- A2: Devolución de Cliente (RMA)
-- Tabla para gestionar retornos de mercadería desde clientes

CREATE TABLE devolucion_cliente (
    id_devolucion_cliente BIGSERIAL PRIMARY KEY,
    nro_devolucion        VARCHAR(20)    NOT NULL UNIQUE,
    nro_doc_salida        VARCHAR(20),                         -- referencia guía/venta original
    cod_almacen           VARCHAR(10)    NOT NULL,
    cod_producto          VARCHAR(30)    NOT NULL,
    lote                  VARCHAR(50),
    cantidad_esperada     DECIMAL(12,3)  NOT NULL,             -- cantidad que el cliente declara devolver
    cantidad_buena        DECIMAL(12,3)  DEFAULT 0,            -- apto para volver a stock
    cantidad_danada       DECIMAL(12,3)  DEFAULT 0,            -- va a cuarentena
    cantidad_destruir     DECIMAL(12,3)  DEFAULT 0,            -- baja / destrucción
    cod_ubicacion_destino     VARCHAR(20),                     -- ubicación donde va la mercadería buena
    cod_ubicacion_cuarentena  VARCHAR(20),                     -- ubicación cuarentena para dañada
    motivo                VARCHAR(200)   NOT NULL,
    observaciones         TEXT,
    cod_estado            VARCHAR(2)     NOT NULL DEFAULT 'PE',-- PE=Pendiente, RC=Recibido, AN=Anulado
    cod_usuario_registro  VARCHAR(20)    NOT NULL,
    cod_usuario_recepcion VARCHAR(20),
    fecha_devolucion      DATE           NOT NULL DEFAULT CURRENT_DATE,
    fecha_recepcion       TIMESTAMPTZ,
    fecha_creacion        TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_devolucion_cliente_almacen ON devolucion_cliente (cod_almacen, cod_estado);
CREATE INDEX idx_devolucion_cliente_doc     ON devolucion_cliente (nro_doc_salida);

COMMENT ON TABLE  devolucion_cliente IS 'RMA - Devoluciones de mercadería por parte del cliente';
COMMENT ON COLUMN devolucion_cliente.cod_estado IS 'PE=Pendiente, RC=Recibido, AN=Anulado';

-- A8: Agenda de Recepción (Booking de camiones / muelles)
CREATE TABLE agenda_recepcion (
    id               BIGSERIAL PRIMARY KEY,
    cod_almacen      VARCHAR(10)  NOT NULL,
    fecha            DATE         NOT NULL,
    hora_inicio      TIME         NOT NULL,
    hora_fin         TIME         NOT NULL,
    muelle           VARCHAR(10)  NOT NULL,
    cod_proveedor    VARCHAR(20),
    nom_proveedor_libre VARCHAR(100),   -- si no está en maestro
    patente          VARCHAR(20),
    nro_documento    VARCHAR(20),       -- OC vinculada al llegar
    cod_estado       VARCHAR(2)   NOT NULL DEFAULT 'PE', -- PE=Pendiente CO=Confirmado AR=Llegó AT=Atendido CA=Cancelado
    observacion      VARCHAR(300),
    cod_usuario      VARCHAR(20),
    created_at       TIMESTAMP    NOT NULL DEFAULT now()
);

-- Índice para consultar por almacén + fecha (vista de calendario)
CREATE INDEX idx_agenda_almacen_fecha ON agenda_recepcion(cod_almacen, fecha);

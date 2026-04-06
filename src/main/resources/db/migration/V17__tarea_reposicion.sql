-- A3: Tareas de Reposición de Ubicaciones de Picking
-- Cuando una ubicación tipo PP/SM queda bajo el stock mínimo,
-- se genera una tarea para que un operador RF reponga desde bulk storage.

CREATE TABLE tarea_reposicion (
    id_tarea              BIGSERIAL      PRIMARY KEY,
    nro_tarea             VARCHAR(20)    NOT NULL UNIQUE,
    cod_almacen           VARCHAR(10)    NOT NULL,
    cod_producto          VARCHAR(30)    NOT NULL,
    cod_ubicacion_destino VARCHAR(20)    NOT NULL,  -- slot de picking (PP/SM) a reponer
    cod_ubicacion_origen  VARCHAR(20),              -- bulk storage de donde viene (se asigna al confirmar)
    cod_lpn_origen        VARCHAR(30),              -- LPN de origen (opcional)
    cantidad_solicitada   DECIMAL(12,3)  NOT NULL,  -- cuánto reponer (diferencia con stock óptimo)
    cantidad_repuesta     DECIMAL(12,3)  DEFAULT 0,
    -- PE=Pendiente, AS=Asignada, RC=Completada, AN=Anulada
    cod_estado            VARCHAR(2)     NOT NULL DEFAULT 'PE',
    cod_usuario_genera    VARCHAR(20)    NOT NULL,
    cod_usuario_ejecuta   VARCHAR(20),
    fecha_creacion        TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    fecha_ejecucion       TIMESTAMPTZ
);

CREATE INDEX idx_tarea_repo_almacen  ON tarea_reposicion (cod_almacen, cod_estado);
CREATE INDEX idx_tarea_repo_producto ON tarea_reposicion (cod_almacen, cod_producto, cod_estado);

COMMENT ON TABLE  tarea_reposicion IS 'Tareas RF para reponer ubicaciones de picking (PP/SM) desde bulk storage';
COMMENT ON COLUMN tarea_reposicion.cod_estado IS 'PE=Pendiente, AS=Asignada, RC=Completada, AN=Anulada';

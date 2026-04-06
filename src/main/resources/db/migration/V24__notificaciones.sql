CREATE TABLE notificacion (
    id              BIGSERIAL PRIMARY KEY,
    cod_almacen     VARCHAR(10) NOT NULL,
    tipo            VARCHAR(20) NOT NULL,        -- RC, PK, STOCK
    titulo          VARCHAR(200) NOT NULL,
    mensaje         VARCHAR(500) NOT NULL,
    nro_documento   VARCHAR(30),
    leida           BOOLEAN NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_notificacion_almacen_leida
    ON notificacion(cod_almacen, leida, created_at DESC);

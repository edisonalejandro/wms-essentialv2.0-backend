-- ============================================================
-- V7 — Sprint 3: Fix check constraints picking
-- ============================================================

-- detalle_salida: agregar estados PK (Pickeado), EP (Empacado)
ALTER TABLE detalle_salida DROP CONSTRAINT IF EXISTS detalle_salida_cod_estado_check;
ALTER TABLE detalle_salida ADD CONSTRAINT detalle_salida_cod_estado_check
    CHECK (cod_estado IN ('PE','PK','EP','DE','CE'));

-- ola: agregar estado PK (Picking Completo) y CE (Cerrado)
ALTER TABLE ola DROP CONSTRAINT IF EXISTS ola_cod_estado_check;
ALTER TABLE ola ADD CONSTRAINT ola_cod_estado_check
    CHECK (cod_estado IN ('PE','EP','PK','CE'));

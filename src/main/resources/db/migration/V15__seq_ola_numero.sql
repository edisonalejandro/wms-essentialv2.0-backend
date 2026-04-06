-- ============================================================
-- V15: Secuencia thread-safe para número de ola (M6 LOGISTICS-AUDIT)
-- ============================================================
-- Reemplaza la generación basada en olaRepo.count() + 1, que puede
-- generar números duplicados bajo carga concurrente, por una secuencia
-- PostgreSQL que garantiza unicidad con NEXTVAL atómico.

CREATE SEQUENCE IF NOT EXISTS seq_ola_numero
    START WITH 1
    INCREMENT BY 1
    NO MAXVALUE
    NO CYCLE;

-- Inicializar la secuencia en el máximo existente para no colisionar
-- con olas ya creadas (si la tabla está vacía, quedará en 1)
SELECT setval('seq_ola_numero', COALESCE((SELECT COUNT(*) FROM ola), 0) + 1, false);

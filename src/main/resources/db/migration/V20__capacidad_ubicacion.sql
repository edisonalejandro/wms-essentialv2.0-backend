-- V20: Capacidad máxima por ubicación (A6)
-- Permite definir límite de unidades en cada ubicación física.
-- Al almacenar o reubicar, el sistema valida que no se supere.

ALTER TABLE ubicacion_fisica
    ADD COLUMN IF NOT EXISTS capacidad_maxima DECIMAL(12,3),
    ADD COLUMN IF NOT EXISTS unidad_capacidad VARCHAR(10) DEFAULT 'UND';

COMMENT ON COLUMN ubicacion_fisica.capacidad_maxima IS
    'Capacidad máxima en unidades. NULL = sin límite.';
COMMENT ON COLUMN ubicacion_fisica.unidad_capacidad IS
    'Unidad de la capacidad: UND, KG, M3. Default UND.';

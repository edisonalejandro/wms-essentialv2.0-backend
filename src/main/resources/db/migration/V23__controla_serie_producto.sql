-- A9: Flag control de series en producto
ALTER TABLE producto ADD COLUMN controla_serie BOOLEAN NOT NULL DEFAULT FALSE;

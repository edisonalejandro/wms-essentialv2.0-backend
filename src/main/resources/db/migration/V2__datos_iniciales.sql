-- V2: Datos iniciales del sistema WMS Essential
-- Perfiles de acceso
INSERT INTO perfil (cod_perfil, nom_perfil, tipo_acceso, cod_estado) VALUES
    ('ADM', 'Administrador',        'ADMIN', 'A'),
    ('SUP', 'Supervisor',           'SUP',   'A'),
    ('OPE', 'Operador',             'OPE',   'A'),
    ('OPI', 'Operador Inventario',  'OPEI',  'A')
ON CONFLICT (cod_perfil) DO NOTHING;

-- Almacén de ejemplo
INSERT INTO almacen (cod_almacen, nom_almacen, direccion, cod_estado) VALUES
    ('ALM01', 'Almacén Principal', 'Dirección por configurar', 'A')
ON CONFLICT (cod_almacen) DO NOTHING;

-- Usuario administrador por defecto
-- Contraseña: Admin2024! (bcrypt hash)
INSERT INTO usuario (cod_usuario, nom_usuario, password_hash, cod_almacen, cod_perfil, cod_estado) VALUES
    ('admin', 'Administrador', '$2b$10$8147mFG5b3bnPNnraKZw/uOJOArgWoSfzK30ivtkhcL/6.aVHUWSq', 'ALM01', 'ADM', 'A')
ON CONFLICT (cod_usuario) DO NOTHING;

-- Tipos de tarea
INSERT INTO tipo_tarea (cod_tarea, nom_tarea, cod_estado) VALUES
    ('100',  'Conteo por Ubicación',    'A'),
    ('101',  'Conteo por Producto',     'A'),
    ('200',  'Picking por Pedido',      'A'),
    ('210',  'Picking por Ola',         'A'),
    ('300',  'Packing',                 'A'),
    ('400',  'Despacho',                'A'),
    ('500',  'Reposición',              'A'),
    ('301',  'Almacenamiento LPN',      'A')
ON CONFLICT (cod_tarea) DO NOTHING;

-- Parámetros del sistema
INSERT INTO parametro (cod_almacen, cod_parametro, valor, descripcion) VALUES
    ('ALM01', 'RECEPCION_PERMITE_EXCESO',  'N', 'Permite recibir más cantidad de la pedida'),
    ('ALM01', 'PICKING_PERMITE_PARCIAL',   'S', 'Permite confirmar picking parcial'),
    ('ALM01', 'LPN_OBLIGATORIO_RECEPCION', 'N', 'LPN obligatorio en recepción de compra'),
    ('ALM01', 'DIAS_VENCIMIENTO_ALERTA',   '30', 'Días de anticipación para alertar vencimiento'),
    ('ALM01', 'CONTEO_CIEGO',              'S', 'Conteo ciego (no muestra cantidad esperada al operador)')
ON CONFLICT (cod_almacen, cod_parametro) DO NOTHING;

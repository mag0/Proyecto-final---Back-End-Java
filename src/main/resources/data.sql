
-- Crear categorias si no existen

INSERT INTO categorias (nombre)
SELECT 'Perifericos'
WHERE NOT EXISTS (
    SELECT 1 FROM categorias WHERE nombre = 'Perifericos'
);

INSERT INTO categorias (nombre)
SELECT 'Monitores'
WHERE NOT EXISTS (
    SELECT 1 FROM categorias WHERE nombre = 'Monitores'
);

INSERT INTO categorias (nombre)
SELECT 'Almacenamiento'
WHERE NOT EXISTS (
    SELECT 1 FROM categorias WHERE nombre = 'Almacenamiento'
);


-- Crear productos si no existen

INSERT INTO productos
(nombre, descripcion, precio, categoria_id, imagen_url, stock)
SELECT
    'Teclado mecanico',
    'Teclado mecanico RGB',
    85000,
    c.id,
    'https://ejemplo.com/teclado.jpg',
    15
FROM categorias c
WHERE c.nombre = 'Perifericos'
AND NOT EXISTS (
    SELECT 1 FROM productos WHERE nombre = 'Teclado mecanico'
);


INSERT INTO productos
(nombre, descripcion, precio, categoria_id, imagen_url, stock)
SELECT
    'Mouse gamer',
    'Mouse optico con iluminacion RGB',
    35000,
    c.id,
    'https://ejemplo.com/mouse.jpg',
    20
FROM categorias c
WHERE c.nombre = 'Perifericos'
AND NOT EXISTS (
    SELECT 1 FROM productos WHERE nombre = 'Mouse gamer'
);


INSERT INTO productos
(nombre, descripcion, precio, categoria_id, imagen_url, stock)
SELECT
    'Monitor 24 pulgadas',
    'Monitor Full HD de 24 pulgadas',
    220000,
    c.id,
    'https://ejemplo.com/monitor.jpg',
    10
FROM categorias c
WHERE c.nombre = 'Monitores'
AND NOT EXISTS (
    SELECT 1 FROM productos WHERE nombre = 'Monitor 24 pulgadas'
);


INSERT INTO productos
(nombre, descripcion, precio, categoria_id, imagen_url, stock)
SELECT
    'Disco SSD 1TB',
    'Unidad de almacenamiento SSD de 1TB',
    120000,
    c.id,
    'https://ejemplo.com/ssd.jpg',
    12
FROM categorias c
WHERE c.nombre = 'Almacenamiento'
AND NOT EXISTS (
    SELECT 1 FROM productos WHERE nombre = 'Disco SSD 1TB'
);

-- Crear usuarios si no existen

INSERT INTO usuarios (nombre, email)
SELECT 'Martin', 'martin@gmail.com'
WHERE NOT EXISTS (
    SELECT 1 FROM usuarios WHERE email = 'martin@gmail.com'
);

INSERT INTO usuarios (nombre, email)
SELECT 'Juan Perez', 'juan@gmail.com'
WHERE NOT EXISTS (
    SELECT 1 FROM usuarios WHERE email = 'juan@gmail.com'
);

INSERT INTO usuarios (nombre, email)
SELECT 'Maria Lopez', 'maria@gmail.com'
WHERE NOT EXISTS (
    SELECT 1 FROM usuarios WHERE email = 'maria@gmail.com'
);

INSERT INTO usuarios (nombre, email)
SELECT 'Carlos Gomez', 'carlos@gmail.com'
WHERE NOT EXISTS (
    SELECT 1 FROM usuarios WHERE email = 'carlos@gmail.com'
);
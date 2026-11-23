-- ==========================================
-- TABLA: CATEGORÍAS
-- ==========================================
DROP TABLE IF EXISTS categorias CASCADE;

CREATE TABLE categorias
(
    id          SERIAL PRIMARY KEY,
    nombre      VARCHAR(100) NOT NULL,
    descripcion VARCHAR(255),
    estado      BOOLEAN      NOT NULL DEFAULT TRUE
);

INSERT INTO categorias (nombre, descripcion, estado)
VALUES ('Abarrotes', 'Productos de consumo diario', TRUE), ('Bebidas', 'Bebidas frías y calientes', TRUE), ('Limpieza', 'Artículos para limpieza del hogar', TRUE), ('Tecnología', 'Accesorios y equipos tecnológicos', TRUE), ('Cuidado Personal', 'Productos de higiene y cuidado personal', TRUE);

SELECT setval(
               pg_get_serial_sequence('categorias', 'id'),
               (SELECT MAX(id) FROM categorias),
               true
       );

SELECT *
FROM categorias;

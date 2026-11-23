-- ==========================================
-- TABLA: PRODUCTOS
-- ==========================================
DROP TABLE IF EXISTS productos CASCADE;

CREATE TABLE productos
(
    id           SERIAL PRIMARY KEY,
    nombre       VARCHAR(100)     NOT NULL,
    precio       DOUBLE PRECISION NOT NULL CHECK (precio >= 0),
    cantidad     INT              NOT NULL CHECK (cantidad >= 0),
    categoria_id INT,
    CONSTRAINT fk_producto_categoria
        FOREIGN KEY (categoria_id)
            REFERENCES categorias (id)
            ON DELETE RESTRICT
);

INSERT INTO productos (nombre, precio, cantidad, categoria_id)
VALUES ('Arroz Integral 2 kg', 4.25, 80, 1), ('Agua Mineral 1.5 L', 0.75, 150, 2), ('Detergente Líquido 1 L', 3.80, 60, 3), ('Audífonos Bluetooth', 24.90, 35, 4), ('Jabón Líquido 500 ml', 2.45, 90, 5);

SELECT setval(
               pg_get_serial_sequence('productos', 'id'),
               (SELECT MAX(id) FROM productos),
               true
       );

SELECT *
FROM productos;

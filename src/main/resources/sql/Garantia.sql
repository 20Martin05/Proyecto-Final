-- ==========================================
-- TABLA: GARANTÍAS
-- ==========================================
DROP TABLE IF EXISTS garantias CASCADE;

CREATE TABLE garantias
(
    id              SERIAL PRIMARY KEY,
    codigo          VARCHAR(30)  NOT NULL UNIQUE,
    descripcion     VARCHAR(255),
    meses_cobertura INT          NOT NULL DEFAULT 12,
    tipo            VARCHAR(50)  NOT NULL DEFAULT 'Fábrica',
    producto_id     INT,
    estado          BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_garantia_producto FOREIGN KEY (producto_id) REFERENCES productos (id)
);

INSERT INTO garantias (codigo, descripcion, meses_cobertura, tipo, producto_id, estado)
VALUES ('GAR-FAB-06', 'Garantía estándar de fábrica para perecibles y consumibles', 6, 'Fábrica', 1, TRUE),
       ('GAR-FAB-12', 'Garantía del fabricante para electrodomésticos y tecnología', 12, 'Fábrica', 2, TRUE),
       ('GAR-EXT-24', 'Garantía extendida con reemplazo inmediato', 24, 'Extendida', 3, TRUE),
       ('GAR-EXT-36', 'Garantía premium total contra fallas y daños técnicos', 36, 'Premium', 4, TRUE),
       ('GAR-PROMO', 'Cobertura promocional de tienda por 3 meses', 3, 'Tienda', 5, TRUE);

SELECT setval(
               pg_get_serial_sequence('garantias', 'id'),
               (SELECT MAX(id) FROM garantias),
               true
       );

SELECT *
FROM garantias;

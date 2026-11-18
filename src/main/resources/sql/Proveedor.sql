-- ==========================================
-- TABLA: PROVEEDORES
-- ==========================================
DROP TABLE IF EXISTS proveedores CASCADE;

CREATE TABLE proveedores
(
    id        SERIAL PRIMARY KEY,
    ruc       VARCHAR(13)  NOT NULL UNIQUE,
    nombre    VARCHAR(150) NOT NULL,
    telefono  VARCHAR(20),
    correo    VARCHAR(100),
    direccion VARCHAR(200),
    estado    BOOLEAN      NOT NULL DEFAULT TRUE
);

INSERT INTO proveedores (ruc, nombre, telefono, correo, direccion, estado)
VALUES ('1790012345001', 'Pronaca S.A.', '022987654', 'ventas@pronaca.com', 'Av. De los Shyris N35-71, Quito', TRUE),
       ('0990023456001', 'Nestlé Ecuador S.A.', '042876543', 'contacto@ec.nestle.com', 'Parque Empresarial Colón, Guayaquil', TRUE),
       ('1790034567001', 'La Fabril S.A.', '052678901', 'atencion@lafabril.com.ec', 'Km 5.5 Vía Manta - Montecristi', TRUE),
       ('0190045678001', 'Lácteos San Antonio C.A.', '072890123', 'pedidos@nutri.com.ec', 'Panamericana Sur Km 10, Cuenca', TRUE),
       ('1790056789001', 'Unilever Andina Ecuador', '023901234', 'info@unilever.com', 'Av. Amazonas y Eloy Alfaro, Quito', TRUE);

SELECT setval(
               pg_get_serial_sequence('proveedores', 'id'),
               (SELECT MAX(id) FROM proveedores),
               true
       );

SELECT *
FROM proveedores;

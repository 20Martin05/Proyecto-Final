-- ==========================================
-- TABLA: SUCURSALES
-- ==========================================
DROP TABLE IF EXISTS sucursales CASCADE;

CREATE TABLE sucursales
(
    id        SERIAL PRIMARY KEY,
    nombre    VARCHAR(100) NOT NULL,
    ciudad    VARCHAR(100) NOT NULL,
    direccion VARCHAR(200) NOT NULL,
    telefono  VARCHAR(20),
    estado    BOOLEAN      NOT NULL DEFAULT TRUE
);

INSERT INTO sucursales (nombre, ciudad, direccion, telefono, estado)
VALUES ('Megamaxi Mall del Sol', 'Guayaquil', 'Av. Juan Tanca Marengo', '042123456', TRUE),
       ('Supermaxi CCI', 'Quito', 'Av. Amazonas y Naciones Unidas', '022345678', TRUE),
       ('Supermaxi El Jardín', 'Quito', 'Av. República y Amazonas', '022456789', TRUE),
       ('Gran Akí Bastión', 'Guayaquil', 'Km 12.5 Vía a Daule', '042567890', TRUE),
       ('Supermaxi Miraflores', 'Cuenca', 'Av. Ordóñez Lasso', '072678901', TRUE);

SELECT setval(
               pg_get_serial_sequence('sucursales', 'id'),
               (SELECT MAX(id) FROM sucursales),
               true
       );

SELECT *
FROM sucursales;

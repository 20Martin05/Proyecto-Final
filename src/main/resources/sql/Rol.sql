-- ==========================================
-- TABLA: ROLES
-- ==========================================
DROP TABLE IF EXISTS roles CASCADE;

CREATE TABLE roles
(
    id          SERIAL PRIMARY KEY,
    nombre      VARCHAR(50) NOT NULL UNIQUE,
    descripcion VARCHAR(255),
    estado      BOOLEAN     NOT NULL DEFAULT TRUE
);

INSERT INTO roles (nombre, descripcion, estado)
VALUES ('Administrador', 'Acceso total a las funciones del sistema', TRUE),
       ('Cajero', 'Registro de cobros, facturación y pagos', TRUE),
       ('Vendedor', 'Atención directa a clientes y cotizaciones', TRUE),
       ('Bodeguero', 'Control de inventario, stock y recepción de compras', TRUE),
       ('Supervisor', 'Supervisión de operaciones de caja y sucursales', TRUE);

SELECT setval(
               pg_get_serial_sequence('roles', 'id'),
               (SELECT MAX(id) FROM roles),
               true
       );

SELECT *
FROM roles;

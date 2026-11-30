-- ==========================================
-- TABLA: ROLES
-- ==========================================
DROP TABLE IF EXISTS roles CASCADE;

CREATE TABLE roles
(
    id           SERIAL PRIMARY KEY,
    nombre       VARCHAR(50)  NOT NULL UNIQUE,
    descripcion  VARCHAR(255),
    nivel_acceso VARCHAR(50),
    permisos     VARCHAR(255),
    estado       BOOLEAN      NOT NULL DEFAULT TRUE
);

-- Roles base utilizados por los usuarios iniciales del sistema.
INSERT INTO roles (nombre, descripcion, nivel_acceso, permisos, estado)
VALUES ('Administrador', 'Control total del sistema', 'Alto', 'CRUD completo', TRUE),
       ('Cajero', 'Gestiona ventas y facturación', 'Medio', 'Ventas y facturas', TRUE),
       ('Vendedor', 'Atiende clientes y cotizaciones', 'Medio', 'Clientes y cotizaciones', TRUE),
       ('Bodeguero', 'Gestiona inventario y garantías', 'Medio', 'Productos e inventario', TRUE),
       ('Supervisor', 'Supervisa operaciones de la sucursal', 'Alto', 'Consultas y reportes', TRUE);

SELECT setval(
               pg_get_serial_sequence('roles', 'id'),
               (SELECT MAX(id) FROM roles),
               true
       );

SELECT *
FROM roles;

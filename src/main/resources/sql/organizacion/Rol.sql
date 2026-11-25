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

SELECT setval(
               pg_get_serial_sequence('roles', 'id'),
               (SELECT MAX(id) FROM roles),
               true
       );

SELECT *
FROM roles;
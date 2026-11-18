-- ==========================================
-- TABLA: USUARIOS
-- ==========================================
DROP TABLE IF EXISTS usuarios CASCADE;

CREATE TABLE usuarios
(
    id          SERIAL PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    password    VARCHAR(100) NOT NULL,
    email       VARCHAR(100) NOT NULL UNIQUE,
    rol_id      INT          NOT NULL,
    empleado_id INT,
    estado      BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_usuario_rol FOREIGN KEY (rol_id) REFERENCES roles (id),
    CONSTRAINT fk_usuario_empleado FOREIGN KEY (empleado_id) REFERENCES empleados (id)
);

INSERT INTO usuarios (username, password, email, rol_id, empleado_id, estado)
VALUES ('admin', 'admin123', 'admin@favorita.com', 1, 1, TRUE),
       ('aparedes', 'cajero123', 'aparedes@favorita.com', 2, 2, TRUE),
       ('lzambrano', 'bodega123', 'lzambrano@favorita.com', 4, 3, TRUE),
       ('dmorales', 'super123', 'dmorales@favorita.com', 5, 4, TRUE),
       ('jcastro', 'ventas123', 'jcastro@favorita.com', 3, 5, TRUE);

SELECT setval(
               pg_get_serial_sequence('usuarios', 'id'),
               (SELECT MAX(id) FROM usuarios),
               true
       );

SELECT *
FROM usuarios;

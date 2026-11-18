-- ==========================================
-- TABLA: EMPLEADOS
-- ==========================================
DROP TABLE IF EXISTS empleados CASCADE;

CREATE TABLE empleados
(
    id          SERIAL PRIMARY KEY,
    nombre      VARCHAR(100) NOT NULL,
    apellido    VARCHAR(100) NOT NULL,
    cedula      VARCHAR(20)  NOT NULL UNIQUE,
    cargo       VARCHAR(100) NOT NULL,
    salario     NUMERIC(10, 2) NOT NULL DEFAULT 460.00,
    sucursal_id INT,
    estado      BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_empleado_sucursal FOREIGN KEY (sucursal_id) REFERENCES sucursales (id)
);

INSERT INTO empleados (nombre, apellido, cedula, cargo, salario, sucursal_id, estado)
VALUES ('Carlos', 'Mendoza', '0912345678', 'Gerente de Tienda', 1200.00, 1, TRUE),
       ('Ana', 'Paredes', '1712345679', 'Cajera Principal', 550.00, 2, TRUE),
       ('Luis', 'Zambrano', '0923456780', 'Bodeguero', 480.00, 1, TRUE),
       ('Diana', 'Morales', '1723456781', 'Supervisora de Ventas', 850.00, 3, TRUE),
       ('Jorge', 'Castro', '0103456782', 'Vendedor de Mostrador', 500.00, 5, TRUE);

SELECT setval(
               pg_get_serial_sequence('empleados', 'id'),
               (SELECT MAX(id) FROM empleados),
               true
       );

SELECT *
FROM empleados;

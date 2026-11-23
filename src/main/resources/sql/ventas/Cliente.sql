-- ==========================================
-- TABLA: CLIENTES
-- ==========================================
DROP TABLE IF EXISTS clientes CASCADE;

CREATE TABLE clientes
(
    id       SERIAL PRIMARY KEY,
    nombre   VARCHAR(100)       NOT NULL,
    apellido VARCHAR(100)       NOT NULL,
    cedula   VARCHAR(20) UNIQUE NOT NULL,
    telefono VARCHAR(20),
    correo   VARCHAR(100)
);

INSERT INTO clientes (nombre, apellido, cedula, telefono, correo)
VALUES ('María', 'López', '0912345678', '0998765432', 'maria.lopez@gmail.com'), ('Jorge', 'Mendoza', '0923456789', '0987654321', 'jorge.mendoza@outlook.com'), ('Camila', 'Paredes', '0934567890', '0976543210', 'camila.paredes@yahoo.com'), ('Andrés', 'Vega', '0945678901', '0965432109', 'andres.vega@hotmail.com'), ('Lucía', 'Castillo', '0956789012', '0954321098', 'lucia.castillo@proton.me');

SELECT setval(
               pg_get_serial_sequence('clientes', 'id'),
               (SELECT MAX(id) FROM clientes),
               true
       );

SELECT *
FROM clientes;

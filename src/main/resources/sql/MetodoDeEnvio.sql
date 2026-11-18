-- ==========================================
-- TABLA: MÉTODOS DE ENVÍO
-- ==========================================
DROP TABLE IF EXISTS metodos_envio CASCADE;

CREATE TABLE metodos_envio
(
    id          SERIAL PRIMARY KEY,
    nombre      VARCHAR(30) UNIQUE NOT NULL,
    descripcion VARCHAR(50),
    estado      BOOLEAN NOT NULL DEFAULT TRUE
);

INSERT INTO metodos_envio (nombre, descripcion, estado)
VALUES ('Retiro en Tienda', 'Retiro presencial en mostrador', TRUE),
       ('Envío Estándar', 'Entrega a domicilio 24-48 horas', TRUE),
       ('Envío Express', 'Entrega a domicilio el mismo día', TRUE),
       ('Servientrega', 'Envío interprovincial por courier', TRUE);

SELECT setval(
               pg_get_serial_sequence('metodos_envio', 'id'),
               (SELECT MAX(id) FROM metodos_envio),
               true
       );

SELECT *
FROM metodos_envio;

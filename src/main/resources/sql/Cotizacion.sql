-- ==========================================
-- TABLA: COTIZACIONES
-- ==========================================
DROP TABLE IF EXISTS cotizaciones CASCADE;

CREATE TABLE cotizaciones
(
    id         SERIAL PRIMARY KEY,
    numero     VARCHAR(30)    NOT NULL UNIQUE,
    fecha      DATE           NOT NULL,
    total      NUMERIC(10, 2) NOT NULL,
    cliente_id INT            NOT NULL,
    validez    INT            NOT NULL DEFAULT 15,
    estado     VARCHAR(30)    NOT NULL DEFAULT 'Vigente',
    CONSTRAINT fk_cotizacion_cliente FOREIGN KEY (cliente_id) REFERENCES clientes (id)
);

INSERT INTO cotizaciones (numero, fecha, total, cliente_id, validez, estado)
VALUES ('COT-2026-0001', '2026-02-01', 345.80, 1, 15, 'Vigente'),
       ('COT-2026-0002', '2026-02-15', 120.50, 2, 15, 'Aceptada'),
       ('COT-2026-0003', '2026-03-01', 890.00, 3, 30, 'Vigente'),
       ('COT-2026-0004', '2026-03-10', 45.00,  4, 7,  'Vigente'),
       ('COT-2026-0005', '2026-03-14', 620.25, 5, 15, 'Pendiente');

SELECT setval(
               pg_get_serial_sequence('cotizaciones', 'id'),
               (SELECT MAX(id) FROM cotizaciones),
               true
       );

SELECT *
FROM cotizaciones;

-- ==========================================
-- TABLA: BONOS DE DESCUENTO
-- ==========================================
DROP TABLE IF EXISTS bonos_descuento CASCADE;

CREATE TABLE bonos_descuento
(
    id            SERIAL PRIMARY KEY,
    codigo        VARCHAR(30)    NOT NULL UNIQUE,
    descripcion   VARCHAR(255),
    porcentaje    NUMERIC(5, 2)  NOT NULL CHECK (porcentaje >= 0 AND porcentaje <= 100),
    monto_minimo  NUMERIC(10, 2) NOT NULL DEFAULT 0.00,
    fecha_inicio  DATE           NOT NULL,
    fecha_fin     DATE           NOT NULL,
    estado        BOOLEAN        NOT NULL DEFAULT TRUE
);

INSERT INTO bonos_descuento (codigo, descripcion, porcentaje, monto_minimo, fecha_inicio, fecha_fin, estado)
VALUES ('BIENVENIDA10', 'Descuento para nuevos clientes registrados', 10.00, 20.00, '2026-01-01', '2026-12-31', TRUE),
       ('BLACKFRIDAY20', 'Descuento especial de temporada de compras', 20.00, 50.00, '2026-11-20', '2026-11-30', TRUE),
       ('MAXIPUNTOS05', 'Descuento de fidelidad por acumulación de puntos', 5.00, 15.00, '2026-01-01', '2026-12-31', TRUE),
       ('CUMPLE15', 'Descuento en el mes de cumpleaños del cliente', 15.00, 30.00, '2026-01-01', '2026-12-31', TRUE),
       ('SUPERNAVIDAD', 'Descuento navideño en compras familiares', 12.00, 40.00, '2026-12-01', '2026-12-25', TRUE);

SELECT setval(
               pg_get_serial_sequence('bonos_descuento', 'id'),
               (SELECT MAX(id) FROM bonos_descuento),
               true
       );

SELECT *
FROM bonos_descuento;

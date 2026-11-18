-- ==========================================
-- TABLA: COMPRAS
-- ==========================================
DROP TABLE IF EXISTS compras CASCADE;

CREATE TABLE compras
(
    id           SERIAL PRIMARY KEY,
    numero       VARCHAR(30)    NOT NULL UNIQUE,
    fecha        DATE           NOT NULL,
    total        NUMERIC(10, 2) NOT NULL,
    proveedor_id INT            NOT NULL,
    sucursal_id  INT,
    estado       VARCHAR(30)    NOT NULL DEFAULT 'Recibida',
    CONSTRAINT fk_compra_proveedor FOREIGN KEY (proveedor_id) REFERENCES proveedores (id),
    CONSTRAINT fk_compra_sucursal FOREIGN KEY (sucursal_id) REFERENCES sucursales (id)
);

INSERT INTO compras (numero, fecha, total, proveedor_id, sucursal_id, estado)
VALUES ('COM-2026-0001', '2026-01-15', 1540.50, 1, 1, 'Recibida'),
       ('COM-2026-0002', '2026-02-10', 890.00, 2, 2, 'Recibida'),
       ('COM-2026-0003', '2026-02-28', 2100.75, 3, 1, 'Recibida'),
       ('COM-2026-0004', '2026-03-05', 650.20, 4, 3, 'Recibida'),
       ('COM-2026-0005', '2026-03-12', 3200.00, 5, 5, 'Pendiente');

SELECT setval(
               pg_get_serial_sequence('compras', 'id'),
               (SELECT MAX(id) FROM compras),
               true
       );

SELECT *
FROM compras;

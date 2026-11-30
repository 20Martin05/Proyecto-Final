DROP TABLE IF EXISTS facturas CASCADE;
CREATE TABLE facturas
(
    id             SERIAL PRIMARY KEY,
    numero         VARCHAR(30) UNIQUE NOT NULL,
    fecha          DATE               NOT NULL,
    subtotal       NUMERIC(10, 2)     NOT NULL,
    impuesto       NUMERIC(10, 2)     NOT NULL,
    total          NUMERIC(10, 2)     NOT NULL,
    cliente_id     INT                NOT NULL,
    metodo_pago_id INT                NOT NULL,
    metodo_envio_id INT,
    bono_id        INT,
    CONSTRAINT fk_factura_cliente FOREIGN KEY (cliente_id) REFERENCES clientes (id),
    CONSTRAINT fk_factura_metodo_pago FOREIGN KEY (metodo_pago_id) REFERENCES metodo_de_pago (id),
    CONSTRAINT fk_factura_metodo_envio FOREIGN KEY (metodo_envio_id) REFERENCES metodos_envio (id),
    CONSTRAINT fk_factura_bono FOREIGN KEY (bono_id) REFERENCES bonos_descuento (id)
);

SELECT setval(
               pg_get_serial_sequence('facturas', 'id'),
               COALESCE((SELECT MAX(id) FROM facturas), 1),
               (SELECT COUNT(*) > 0 FROM facturas)
       );

SELECT *
FROM facturas;

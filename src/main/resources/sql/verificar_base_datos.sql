-- Verificación de tablas, registros, relaciones y secuencias.
SELECT current_database() AS base_de_datos, current_user AS usuario, version();
SELECT schemaname, tablename FROM pg_tables WHERE schemaname = 'public' ORDER BY tablename;
SELECT tabla, registros FROM (
 SELECT 'roles' tabla, COUNT(*) registros FROM roles UNION ALL SELECT 'sucursales', COUNT(*) FROM sucursales UNION ALL SELECT 'empleados', COUNT(*) FROM empleados UNION ALL SELECT 'usuarios', COUNT(*) FROM usuarios UNION ALL SELECT 'proveedores', COUNT(*) FROM proveedores UNION ALL SELECT 'compras', COUNT(*) FROM compras UNION ALL SELECT 'categorias', COUNT(*) FROM categorias UNION ALL SELECT 'productos', COUNT(*) FROM productos UNION ALL SELECT 'garantias', COUNT(*) FROM garantias UNION ALL SELECT 'clientes', COUNT(*) FROM clientes UNION ALL SELECT 'metodo_de_pago', COUNT(*) FROM metodo_de_pago UNION ALL SELECT 'metodos_envio', COUNT(*) FROM metodos_envio UNION ALL SELECT 'bonos_descuento', COUNT(*) FROM bonos_descuento UNION ALL SELECT 'cotizaciones', COUNT(*) FROM cotizaciones UNION ALL SELECT 'facturas', COUNT(*) FROM facturas UNION ALL SELECT 'factura_detalle', COUNT(*) FROM factura_detalle
) conteos ORDER BY tabla;
SELECT column_name, data_type, is_nullable FROM information_schema.columns WHERE table_schema='public' AND table_name='metodos_envio' ORDER BY ordinal_position;
SELECT sequence_name, last_value FROM information_schema.sequences WHERE sequence_schema='public' ORDER BY sequence_name;
-- Las siguientes consultas deben devolver cero filas si no hay claves huérfanas.
SELECT u.id, u.rol_id FROM usuarios u LEFT JOIN roles r ON r.id=u.rol_id WHERE r.id IS NULL;
SELECT p.id, p.categoria_id FROM productos p LEFT JOIN categorias c ON c.id=p.categoria_id WHERE p.categoria_id IS NOT NULL AND c.id IS NULL;
SELECT fd.id, fd.factura_id, fd.producto_id FROM factura_detalle fd LEFT JOIN facturas f ON f.id=fd.factura_id LEFT JOIN productos p ON p.id=fd.producto_id WHERE f.id IS NULL OR p.id IS NULL;

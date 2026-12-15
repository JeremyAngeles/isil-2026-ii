-- Solo lectura. Ejecutar en MySQL después del Runner.
USE pedidosdb;
SELECT p.id,p.cliente,p.producto_codigo,p.cantidad,p.precio_unitario,p.total,p.revisado,
 r.id AS revision_id,r.observacion,r.fecha_revision
FROM pedido p LEFT JOIN pedido_revision r ON p.id=r.pedido_id
WHERE p.cliente IN ('EI02-DEMO-REVISADO','EI02-DEMO-PENDIENTE') ORDER BY p.id DESC;
SELECT id FROM pedido WHERE id=2147483647; -- Debe estar vacío antes del Runner.

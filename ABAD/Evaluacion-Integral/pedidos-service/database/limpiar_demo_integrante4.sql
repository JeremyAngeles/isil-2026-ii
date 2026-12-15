-- SOLO base desechable de laboratorio. No ejecutar sobre datos compartidos sin permiso.
-- Elimina únicamente pedidos etiquetados por la colección. No restaura stock remotamente.
USE pedidosdb;
START TRANSACTION;
DELETE r FROM pedido_revision r JOIN pedido p ON p.id=r.pedido_id
WHERE p.cliente IN ('EI02-DEMO-REVISADO','EI02-DEMO-PENDIENTE');
DELETE FROM pedido WHERE cliente IN ('EI02-DEMO-REVISADO','EI02-DEMO-PENDIENTE');
COMMIT;
-- Si es un entorno aislado, ejecutar también el reset de stock existente en SQL Server.

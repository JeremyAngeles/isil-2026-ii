-- Solo lectura. Ejecutar antes y después del Runner en SQL Server.
USE InventarioDB;
SELECT SYSDATETIME() AS fecha_evidencia, id, codigo, nombre, precio, stock, version
FROM dbo.producto_inventario WHERE codigo = 'LAP-001';

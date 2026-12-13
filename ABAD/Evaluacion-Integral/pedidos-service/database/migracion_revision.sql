USE pedidosdb;

-- Agrega pedido.revisado solo si no existe
SET @existe := (SELECT COUNT(*) FROM information_schema.columns
                WHERE table_schema = DATABASE()
                  AND table_name = 'pedido' AND column_name = 'revisado');
SET @ddl := IF(@existe = 0,
    'ALTER TABLE pedido ADD COLUMN revisado BOOLEAN NOT NULL DEFAULT FALSE',
    'SELECT ''La columna revisado ya existe''');
PREPARE sentencia FROM @ddl;
EXECUTE sentencia;
DEALLOCATE PREPARE sentencia;

CREATE TABLE IF NOT EXISTS pedido_revision (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    pedido_id      BIGINT       NOT NULL,
    observacion    VARCHAR(255) NOT NULL,
    fecha_revision DATETIME     NOT NULL,
    CONSTRAINT uk_pedido_revision_pedido UNIQUE (pedido_id),
    CONSTRAINT fk_pedido_revision_pedido
    FOREIGN KEY (pedido_id) REFERENCES pedido (id)
    );
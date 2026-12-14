DROP TABLE IF EXISTS pedido_revision;
DROP TABLE IF EXISTS pedido;

CREATE TABLE pedido (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cliente VARCHAR(120) NOT NULL,
    producto_codigo VARCHAR(30) NOT NULL,
    producto_nombre VARCHAR(120) NOT NULL,
    precio_unitario DECIMAL(12,2) NOT NULL,
    cantidad INT NOT NULL,
    total DECIMAL(12,2) NOT NULL,
    fecha TIMESTAMP NOT NULL,
    revisado BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE pedido_revision (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    pedido_id BIGINT NOT NULL UNIQUE,
    observacion VARCHAR(255) NOT NULL,
    fecha_revision TIMESTAMP NOT NULL,
    CONSTRAINT ck_observacion_prueba
        CHECK (observacion <> 'FALLAR'),
    FOREIGN KEY (pedido_id) REFERENCES pedido (id)
);

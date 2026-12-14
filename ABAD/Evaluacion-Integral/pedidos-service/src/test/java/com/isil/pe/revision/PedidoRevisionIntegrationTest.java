package com.isil.pe.revision;

import com.isil.pe.service.PedidoRevisionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class PedidoRevisionIntegrationTest {

    @Autowired
    private PedidoRevisionService service;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void prepararDatos() {
        jdbc.update("DELETE FROM pedido_revision");
        jdbc.update("DELETE FROM pedido");

        jdbc.update("""
            INSERT INTO pedido (
                id,
                cliente,
                producto_codigo,
                producto_nombre,
                precio_unitario,
                cantidad,
                total,
                fecha
            )
            VALUES (
                1,
                'Cliente prueba',
                'P001',
                'Producto prueba',
                10.00,
                2,
                20.00,
                CURRENT_TIMESTAMP
            )
            """);
    }

    @Test
    void revisionValidaHaceCommit() {

        service.revisar(1, "Conforme");

        assertTrue(estaRevisado());
        assertEquals(1, filasDeRevision());
    }

    @Test
    void falloEnInsertRevierteElUpdate() {

        assertThrows(
            DataIntegrityViolationException.class,
            () -> service.revisar(1, "FALLAR")
        );

        assertFalse(estaRevisado());
        assertEquals(0, filasDeRevision());
    }

    private boolean estaRevisado() {
        return Boolean.TRUE.equals(
            jdbc.queryForObject(
                "SELECT revisado FROM pedido WHERE id = 1",
                Boolean.class
            )
        );
    }

    private int filasDeRevision() {
        return jdbc.queryForObject(
            "SELECT COUNT(*) FROM pedido_revision",
            Integer.class
        );
    }
}

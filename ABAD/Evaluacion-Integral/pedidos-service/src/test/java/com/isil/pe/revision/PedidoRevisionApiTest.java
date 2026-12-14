package com.isil.pe.revision;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

/**/
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PedidoRevisionApiTest {
    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void prepararDatos() {
        jdbc.update("DELETE FROM pedido_revision");
        jdbc.update("DELETE FROM pedido");
        jdbc.update("""
        INSERT INTO pedido (id, cliente, producto_codigo, producto_nombre, precio_unitario, cantidad, total, fecha)
        VALUES (1, 'Cliente prueba', 'P001', 'Producto prueba', 10.00, 2, 20.00, CURRENT_TIMESTAMP)
        """);
    }

    @Test
    void revisionDuplicadaDevuelve409() throws Exception {
        revisar(1, "Conforme").andExpect(status().isCreated())
                .andExpect(jsonPath("$.pedidoId").value(1))
                .andExpect(jsonPath("$.revisado").value(true));

        revisar(1, "Otra observacion").andExpect(status().isConflict());
    }

    @Test
    void observacionVaciaDevuelve400() throws Exception {
        revisar(1, "   ").andExpect(status().isBadRequest());
    }

    @Test
    void pedidoInexistenteDevuelve404() throws Exception {
        revisar(999, "Conforme").andExpect(status().isNotFound());
    }

    private ResultActions revisar(long id, String observacion) throws Exception {
        return mvc.perform(post("/api/v1/pedidos/{id}/revisiones", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"observacion\":\"" + observacion + "\"}"));
    }
}

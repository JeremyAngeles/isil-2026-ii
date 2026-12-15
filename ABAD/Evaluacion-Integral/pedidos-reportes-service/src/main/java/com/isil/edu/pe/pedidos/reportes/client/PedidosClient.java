package com.isil.edu.pe.pedidos.reportes.client;

import com.isil.edu.pe.pedidos.reportes.client.dto.PedidoRevisionResponse;
import java.util.List;

public interface PedidosClient {

    /**
     * Consulta los pedidos y sus revisiones.
     *
     * @param estado PENDIENTE, REVISADO o null para consultar todos.
     * @return lista de pedidos con información de revisión.
     */
    List<PedidoRevisionResponse> listarRevisiones(String estado);
}

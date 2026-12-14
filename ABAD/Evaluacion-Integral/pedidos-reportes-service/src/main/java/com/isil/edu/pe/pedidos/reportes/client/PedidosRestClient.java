package com.isil.edu.pe.pedidos.reportes.client;

import com.isil.edu.pe.pedidos.reportes.client.dto.PedidoRevisionResponse;
import com.isil.edu.pe.pedidos.reportes.exception.PedidosNoDisponibleException;
import java.util.List;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

@Component
public class PedidosRestClient implements PedidosClient {

    private final RestClient restClient;

    public PedidosRestClient(
            @Qualifier("pedidosRestClientBuilder")
            RestClient.Builder builder,
            @Value("${pedidos.api.base-url:http://pedidos-service}")
            String baseUrl) {

        this.restClient = builder
                .baseUrl(baseUrl)
                .build();
    }

    @Override
    public List<PedidoRevisionResponse> listarRevisiones(String estado) {

        try {
            List<PedidoRevisionResponse> respuesta = restClient
                    .get()
                    .uri(uriBuilder -> {
                        var uri = uriBuilder
                                .path("/api/v1/pedidos/revisiones");

                        if (estado != null && !estado.isBlank()) {
                            uri.queryParam("estado", estado);
                        }

                        return uri.build();
                    })
                    .retrieve()
                    .body(new ParameterizedTypeReference<
                            List<PedidoRevisionResponse>>() {});

            return respuesta != null ? respuesta : List.of();

        } catch (ResourceAccessException |
                 HttpServerErrorException ex) {

            throw new PedidosNoDisponibleException(
                    "No fue posible consultar el servicio de Pedidos.",
                    ex
            );
        }
    }
}

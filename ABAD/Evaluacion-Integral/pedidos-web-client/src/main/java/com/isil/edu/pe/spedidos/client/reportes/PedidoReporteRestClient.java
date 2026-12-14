package com.isil.edu.pe.spedidos.client.reportes;

import com.isil.edu.pe.spedidos.client.reportes.dto.PedidoReporteResponse;
import com.isil.edu.pe.spedidos.client.reportes.dto.ProductoVendidoResponse;
import com.isil.edu.pe.spedidos.client.reportes.dto.ResumenPedidosResponse;
import com.isil.edu.pe.spedidos.client.reportes.dto.PedidoRevisionResponse;
import com.isil.edu.pe.spedidos.client.reportes.dto.EstadisticasRevisionesResponse;
import java.util.List;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Component
public class PedidoReporteRestClient implements PedidoReporteClient {

    private final RestClient restClient;
    private final String baseUrl;

    public PedidoReporteRestClient(
            @Qualifier("pedidoReporteHttpClient") RestClient restClient,
            @Value("${pedido-reportes.api.base-url}") String baseUrl) {
        this.restClient = restClient;
        this.baseUrl = baseUrl;
    }

    @Override
    public ResumenPedidosResponse obtenerResumen() {
        try {
            ResumenPedidosResponse response = restClient.get()
                    .uri(baseUrl + "/estadisticas/resumen")
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(ResumenPedidosResponse.class);

            if (response == null) {
                throw new PedidoReporteNoDisponibleException(
                        "El servicio de reportes devolvió una respuesta vacía.", null);
            }

            return response;

        } catch (RestClientResponseException | ResourceAccessException e) {
            throw noDisponible(e);
        }
    }

    @Override
    public List<PedidoReporteResponse> buscarPorCliente(String cliente) {
        if (cliente == null || cliente.isBlank()) {
            return List.of();
        }

        try {
            List<PedidoReporteResponse> response = restClient.get()
                    .uri(baseUrl + "?cliente={cliente}", cliente.trim())
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<PedidoReporteResponse>>() {});

            return response == null ? List.of() : response;

        } catch (RestClientResponseException | ResourceAccessException e) {
            throw noDisponible(e);
        }
    }

    @Override
    public List<ProductoVendidoResponse> listarProductosMasVendidos() {
        try {
            List<ProductoVendidoResponse> response = restClient.get()
                    .uri(baseUrl + "/estadisticas/productos")
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<ProductoVendidoResponse>>() {});

            return response == null ? List.of() : response;

        } catch (RestClientResponseException | ResourceAccessException e) {
            throw noDisponible(e);
        }
    }

    // ==========================================
    // SUPERVISIÓN DE PEDIDOS
    // ==========================================


    @Override
    public List<PedidoRevisionResponse> listarRevisiones(String estado) {
        try {
            List<PedidoRevisionResponse> response;

            if (estado == null || estado.isBlank()) {
                response = restClient.get()
                        .uri(baseUrl + "/revisiones")
                        .accept(MediaType.APPLICATION_JSON)
                        .retrieve()
                        .body(new ParameterizedTypeReference<
                                List<PedidoRevisionResponse>>() {});
            } else {
                response = restClient.get()
                        .uri(baseUrl + "/revisiones?estado={estado}", estado.trim())
                        .accept(MediaType.APPLICATION_JSON)
                        .retrieve()
                        .body(new ParameterizedTypeReference<
                                List<PedidoRevisionResponse>>() {});
            }

            if (response == null) {
                throw new PedidoReporteNoDisponibleException(
                        "El servicio de reportes devolvió una lista vacía de respuesta.",
                        null
                );
            }

            return response;

        } catch (RestClientResponseException | ResourceAccessException e) {
            throw noDisponible(e);
        }
    }


    @Override
    public EstadisticasRevisionesResponse obtenerEstadisticasRevisiones() {
        try {
            EstadisticasRevisionesResponse response = restClient.get()
                    .uri(baseUrl + "/estadisticas/revisiones")
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(EstadisticasRevisionesResponse.class);

            if (response == null) {
                throw new PedidoReporteNoDisponibleException(
                        "El servicio de reportes devolvió estadísticas vacías.", null);
            }

            return response;

        } catch (RestClientResponseException | ResourceAccessException e) {
            throw noDisponible(e);
        }
    }

    private PedidoReporteNoDisponibleException noDisponible(Exception e) {
        return new PedidoReporteNoDisponibleException(
                "No fue posible obtener información de pedidos-reportes-service "
                        + "a través del Gateway. Verifique que los servicios estén disponibles.",
                e);
    }
}

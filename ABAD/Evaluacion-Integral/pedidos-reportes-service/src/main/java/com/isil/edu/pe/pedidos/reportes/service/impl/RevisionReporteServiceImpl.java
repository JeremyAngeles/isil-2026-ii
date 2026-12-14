package com.isil.edu.pe.pedidos.reportes.service.impl;

import com.isil.edu.pe.pedidos.reportes.client.PedidosClient;
import com.isil.edu.pe.pedidos.reportes.client.dto.PedidoRevisionResponse;
import com.isil.edu.pe.pedidos.reportes.service.EstadisticasRevisionesResponse;
import com.isil.edu.pe.pedidos.reportes.service.RevisionReporteService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;

@Service
public class RevisionReporteServiceImpl implements RevisionReporteService {

    private final PedidosClient pedidosClient;

    public RevisionReporteServiceImpl(PedidosClient pedidosClient) {
        this.pedidosClient = pedidosClient;
    }

    @Override
    public List<PedidoRevisionResponse> listarRevisiones(String estado) {
        String estadoNormalizado = normalizarEstado(estado);
        return pedidosClient.listarRevisiones(estadoNormalizado);
    }

    @Override
    public EstadisticasRevisionesResponse obtenerEstadisticas() {

        // Se consulta la lista completa, sin aplicar filtros.
        List<PedidoRevisionResponse> pedidos =
                pedidosClient.listarRevisiones(null);

        long totalPedidos = pedidos.size();

        long totalRevisados = pedidos.stream()
                .filter(PedidoRevisionResponse::isRevisado)
                .count();

        long totalPendientes = totalPedidos - totalRevisados;

        BigDecimal porcentaje = BigDecimal.ZERO;

        if (totalPedidos > 0) {
            porcentaje = BigDecimal.valueOf(totalRevisados)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(
                            BigDecimal.valueOf(totalPedidos),
                            2,
                            RoundingMode.HALF_UP
                    );
        }

        return new EstadisticasRevisionesResponse(
                totalPedidos,
                totalRevisados,
                totalPendientes,
                porcentaje
        );
    }

    private String normalizarEstado(String estado) {

        if (estado == null || estado.isBlank()) {
            return null;
        }

        String valor = estado.trim().toUpperCase(Locale.ROOT);

        if (!valor.equals("PENDIENTE") && !valor.equals("REVISADO")) {
            throw new IllegalArgumentException(
                    "El estado debe ser PENDIENTE o REVISADO."
            );
        }

        return valor;
    }
}

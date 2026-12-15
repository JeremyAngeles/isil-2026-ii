package com.isil.edu.pe.pedidos.reportes.service;

import com.isil.edu.pe.pedidos.reportes.client.dto.PedidoRevisionResponse;

import java.util.List;

public interface RevisionReporteService {

    List<PedidoRevisionResponse> listarRevisiones(String estado);

    EstadisticasRevisionesResponse obtenerEstadisticas();
}

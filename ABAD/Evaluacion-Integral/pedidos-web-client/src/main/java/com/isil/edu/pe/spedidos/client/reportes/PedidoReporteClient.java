package com.isil.edu.pe.spedidos.client.reportes;

import com.isil.edu.pe.spedidos.client.reportes.dto.PedidoReporteResponse;
import com.isil.edu.pe.spedidos.client.reportes.dto.ProductoVendidoResponse;
import com.isil.edu.pe.spedidos.client.reportes.dto.ResumenPedidosResponse;
import com.isil.edu.pe.spedidos.client.reportes.dto.PedidoRevisionResponse;
import com.isil.edu.pe.spedidos.client.reportes.dto.EstadisticasRevisionesResponse;

import java.util.List;

public interface PedidoReporteClient {

    // Consultas históricas
    ResumenPedidosResponse obtenerResumen();

    List<PedidoReporteResponse> buscarPorCliente(String cliente);

    List<ProductoVendidoResponse> listarProductosMasVendidos();

    // Supervisión de pedidos
    List<PedidoRevisionResponse> listarRevisiones(String estado);

    EstadisticasRevisionesResponse obtenerEstadisticasRevisiones();
}

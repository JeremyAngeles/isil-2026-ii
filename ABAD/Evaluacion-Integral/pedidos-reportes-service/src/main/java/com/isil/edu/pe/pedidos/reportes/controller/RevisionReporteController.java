package com.isil.edu.pe.pedidos.reportes.controller;

import com.isil.edu.pe.pedidos.reportes.client.dto.PedidoRevisionResponse;
import com.isil.edu.pe.pedidos.reportes.exception.PedidosNoDisponibleException;
import com.isil.edu.pe.pedidos.reportes.service.EstadisticasRevisionesResponse;
import com.isil.edu.pe.pedidos.reportes.service.RevisionReporteService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.List;

@RestController
public class RevisionReporteController {

    private final RevisionReporteService revisionReporteService;

    public RevisionReporteController(
            RevisionReporteService revisionReporteService) {
        this.revisionReporteService = revisionReporteService;
    }

    @GetMapping("/api/v1/pedidos/revisiones")
    public List<PedidoRevisionResponse> listarRevisiones(
            @RequestParam(required = false) String estado) {

        return revisionReporteService.listarRevisiones(estado);
    }

    @GetMapping("/api/v1/reportes/estadisticas/revisiones")
    public EstadisticasRevisionesResponse obtenerEstadisticas() {

        return revisionReporteService.obtenerEstadisticas();
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(
            IllegalArgumentException.class)
    public ProblemDetail manejarEstadoInvalido(
            IllegalArgumentException ex) {

        return ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(
            PedidosNoDisponibleException.class)
    public ProblemDetail manejarPedidosNoDisponible(
            PedidosNoDisponibleException ex) {

        return ProblemDetail.forStatusAndDetail(
                HttpStatus.SERVICE_UNAVAILABLE,
                ex.getMessage()
        );
    }
}

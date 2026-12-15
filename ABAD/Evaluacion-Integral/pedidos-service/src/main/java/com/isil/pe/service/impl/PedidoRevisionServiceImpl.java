package com.isil.pe.service.impl;

import com.isil.pe.controller.dto.PedidoRevisionDto;
import com.isil.pe.controller.dto.RevisionResponse;
import com.isil.pe.exception.PedidoException;
import com.isil.pe.exception.PedidoNoEncontradoException;
import com.isil.pe.exception.RevisionDuplicadaException;
import com.isil.pe.repository.PedidoRevisionJdbcRepository;
import com.isil.pe.service.PedidoRevisionService;
import org.springframework.stereotype.Service;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;


/**/
@Service
public class PedidoRevisionServiceImpl implements PedidoRevisionService {

    private final PedidoRevisionJdbcRepository repository;

    public PedidoRevisionServiceImpl(PedidoRevisionJdbcRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public RevisionResponse revisar(long pedidoId, String observacion) {
        if (pedidoId <= 0) {
            throw new PedidoException("El ID del pedido debe ser mayor que cero.");
        }
        if (observacion == null || observacion.isBlank()) {
            throw new PedidoException("La observación es obligatoria.");
        }
        String texto = observacion.trim();
        if (texto.length() > 255) {
            throw new PedidoException("La observación no puede superar los 255 caracteres.");
        }

        if (repository.marcarRevisado(pedidoId) == 0) {
            if (!repository.existePedido(pedidoId)) {
                throw new PedidoNoEncontradoException(pedidoId);
            }
            throw new RevisionDuplicadaException(pedidoId);
        }

        LocalDateTime fecha = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        try {
            repository.insertarRevision(pedidoId, texto, fecha);
        } catch (DuplicateKeyException e) {
            throw new RevisionDuplicadaException(pedidoId);
        }
        return new RevisionResponse(pedidoId, true, texto, fecha);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PedidoRevisionDto> listar(String estado) {
        if (estado == null) {
            return repository.listar(null);
        }
        return switch (estado.trim().toUpperCase(Locale.ROOT)) {
            case "PENDIENTE" -> repository.listar(false);
            case "REVISADO" -> repository.listar(true);
            default -> throw new PedidoException("Estado inválido. Use PENDIENTE o REVISADO.");
        };
    }
}

package com.isil.pe.service;

import com.isil.pe.controller.dto.PedidoRevisionDto;
import com.isil.pe.controller.dto.RevisionResponse;

import java.util.List;
/**/
public interface PedidoRevisionService {
    RevisionResponse revisar(long pedidoId, String observacion);
    List<PedidoRevisionDto> listar(String estado);
}

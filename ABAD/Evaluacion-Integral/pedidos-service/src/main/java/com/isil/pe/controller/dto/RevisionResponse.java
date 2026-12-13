package com.isil.pe.controller.dto;

import java.time.LocalDateTime;
/**/
public record RevisionResponse(Long pedidoId, boolean revisado, String observacion,
                               LocalDateTime fechaRevision){
}

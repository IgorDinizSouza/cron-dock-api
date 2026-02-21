package com.agendamento.api.v1.domain.dto.response;

import com.agendamento.api.v1.domain.enumeration.Status;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record EmbalagemResponse(
        Long grupoEmpresarialId,
        Long id,
        Long idProduto,
        Integer digito,
        String codigoBarra,
        String sigla,
        BigDecimal multiplicador1,
        BigDecimal multiplicador2,
        Status status,
        LocalDateTime dataCriacao
) {}
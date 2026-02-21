package com.agendamento.api.v1.domain.dto.response;

import java.math.BigDecimal;

public record NotaFiscalItemResponse(
        Long id,
        Long filial,
        Long idPedido,
        Long produtoId,
        Long embalagemId,
        BigDecimal qtdeReceb
) {}
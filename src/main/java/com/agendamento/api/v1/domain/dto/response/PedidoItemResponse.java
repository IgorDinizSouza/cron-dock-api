package com.agendamento.api.v1.domain.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PedidoItemResponse(
        Long id,
        Long filialId,
        Integer sequencia,
        Long produtoId,
        Long embalagemId,
        LocalDate dataEntrega,
        BigDecimal qtdPedida,
        BigDecimal qtdRecebida,
        Integer cargaPalet,
        Integer abc,
        BigDecimal participacaoItem
) {}

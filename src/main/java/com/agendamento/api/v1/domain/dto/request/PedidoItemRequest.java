package com.agendamento.api.v1.domain.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PedidoItemRequest(
        Long filial,
        Integer sequencia,
        Long idProduto,
        Long idEmbalagem,
        @JsonFormat(pattern = "dd/MM/yyyy")
        LocalDate dataEntrega,
        BigDecimal qtdPedida,
        BigDecimal qtdRecebida,
        Integer cargaPalet,
        Integer abc,
        BigDecimal participacaotem
) {}
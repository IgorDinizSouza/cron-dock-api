package com.agendamento.api.v1.domain.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public record NotaFiscalItemRequest(
        Long idFilial,
        Long idPedido,
        Long idProduto,
        Long idEmbalagem,
        @JsonProperty("qtde_receb") BigDecimal qtdeReceb
) {}
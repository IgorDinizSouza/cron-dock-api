package com.agendamento.api.v1.domain.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PedidoStatusRequest(

        @NotNull(message = "idPedido é obrigatório")
        Long idPedido,

        @NotNull(message = "statusPedido é obrigatório")
        @Positive(message = "statusPedido deve ser maior que zero")
        Integer statusPedido
) {}
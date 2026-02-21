package com.agendamento.api.v1.domain.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record AutonomiaRequest(

        @NotNull(message = "grupoEmpresarialId é obrigatório")
        Long grupoEmpresarialId,

        @NotNull(message = "idFilial é obrigatório")
        Long idFilial,

        @NotNull(message = "idProduto é obrigatório")
        Long idProduto,

        @NotNull(message = "autonomia é obrigatória")
        @Min(value = 0, message = "autonomia deve ser maior ou igual a 0")
        @Max(value = 3650, message = "autonomia deve ser menor ou igual a 3650")
        Integer autonomia
) {}

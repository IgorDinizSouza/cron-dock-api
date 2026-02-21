package com.agendamento.api.v1.domain.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CompradorRequest(

        @NotNull(message = "grupoEmpresarialId é obrigatório")
        Long grupoEmpresarialId,

        @NotNull(message = "id é obrigatório")
        Long id,

        @NotBlank(message = "descricao é obrigatória")
        @Size(max = 150, message = "descricao deve ter no máximo 150 caracteres")
        String descricao
) {}

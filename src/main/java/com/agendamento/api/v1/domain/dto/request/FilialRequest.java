package com.agendamento.api.v1.domain.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record FilialRequest(

        @NotNull(message = "grupoEmpresarialId é obrigatório")
        Long grupoEmpresarialId,

        @NotNull(message = "id é obrigatório")
        Long id,

        @NotBlank(message = "descricao é obrigatória")
        @Size(max = 200, message = "descricao deve ter no máximo 200 caracteres")
        String descricao,

        @NotBlank(message = "cnpj é obrigatório")
        @Pattern(regexp = "\\d{11,14}", message = "cnpj deve conter apenas dígitos (11 a 14)")
        String cnpj,

        String endereco,
        String bairro,
        String codigoIbgeCidade,

        @Pattern(regexp = "^[A-Z]{2}$", message = "UF deve ter 2 letras maiúsculas")
        String uf,

        String cep,
        Integer cd,
        Integer wms,
        Integer flagRegional,
        String descricaoRegional
) {}
package com.agendamento.api.v1.domain.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record FornecedorRequest(

        @NotNull(message = "grupoEmpresarialId é obrigatório")
        Long grupoEmpresarialId,

        @NotBlank(message = "cnpj é obrigatório")
        @Pattern(regexp = "\\d{14}", message = "cnpj deve conter exatamente 14 dígitos numéricos")
        String cnpj,

        @NotBlank(message = "razaoSocial é obrigatória")
        @Size(max = 200, message = "razaoSocial deve ter no máximo 200 caracteres")
        String razaoSocial,

        @NotBlank(message = "cidade é obrigatória")
        @Size(max = 150, message = "cidade deve ter no máximo 150 caracteres")
        String cidade,

        @NotBlank(message = "uf é obrigatória")
        @Pattern(regexp = "^[A-Z]{2}$", message = "uf deve conter exatamente 2 letras maiúsculas")
        String uf,

        @NotNull(message = "dataCadastro é obrigatória")
        @JsonFormat(pattern = "dd/MM/yyyy")
        LocalDate dataCadastro

) {}

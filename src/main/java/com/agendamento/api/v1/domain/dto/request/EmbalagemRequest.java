package com.agendamento.api.v1.domain.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record EmbalagemRequest(

        @NotNull(message = "grupoEmpresarialId é obrigatório")
        Long grupoEmpresarialId,

        @NotNull(message = "id é obrigatório")
        Long id,

        @NotNull(message = "idProduto é obrigatório")
        Long idProduto,

        @NotNull(message = "digito é obrigatório")
        @Min(value = 0, message = "digito deve ser maior ou igual a 0")
        Integer digito,

        @NotBlank(message = "codigoBarra é obrigatório")
        @Size(max = 50, message = "codigoBarra deve ter no máximo 50 caracteres")
        String codigoBarra,

        @NotBlank(message = "sigla é obrigatória")
        @Size(max = 10, message = "sigla deve ter no máximo 10 caracteres")
        String sigla,

        @NotNull(message = "multiplicador_1 é obrigatório")
        @DecimalMin(value = "0.0", inclusive = true, message = "multiplicador_1 deve ser maior ou igual a 0")
        @JsonProperty("multiplicador_1")
        BigDecimal multiplicador1,

        @NotNull(message = "multiplicador_2 é obrigatório")
        @DecimalMin(value = "0.0", inclusive = true, message = "multiplicador_2 deve ser maior ou igual a 0")
        @JsonProperty("multiplicador_2")
        BigDecimal multiplicador2
) {}

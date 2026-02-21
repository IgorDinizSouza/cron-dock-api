package com.agendamento.api.v1.domain.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ProdutoRequest(

        @NotNull(message = "grupoEmpresarialId é obrigatório")
        Long grupoEmpresarialId,

        @NotNull(message = "id é obrigatório")
        Long id,

        @NotBlank(message = "descricao é obrigatória")
        @Size(max = 200, message = "descricao deve ter no máximo 200 caracteres")
        String descricao,

        @Size(max = 200, message = "complemento deve ter no máximo 200 caracteres")
        String complemento,

        @Min(value = 0, message = "lastro deve ser maior ou igual a 0")
        Integer lastro,

        @DecimalMin(value = "0.0", inclusive = true, message = "altura deve ser maior ou igual a 0")
        BigDecimal altura,

        @Size(max = 50, message = "peso deve ter no máximo 50 caracteres")
        String peso,

        @Size(max = 50, message = "pesoLiquido deve ter no máximo 50 caracteres")
        String pesoLiquido,

        Long composicao,

        @NotNull(message = "comprador é obrigatório")
        Long comprador,

        @NotNull(message = "dataCadastro é obrigatória")
        @JsonFormat(pattern = "dd/MM/yyyy")
        LocalDate dataCadastro
) {}

package com.agendamento.api.v1.domain.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.List;

public record NotaFiscalRequest(

        @NotNull(message = "grupoEmpresarialId é obrigatório")
        Long grupoEmpresarialId,

        @NotNull(message = "id é obrigatório")
        Long id,

        @NotBlank(message = "cnpjFornecedor é obrigatório")
        @Pattern(regexp = "\\d{14}", message = "cnpjFornecedor deve conter exatamente 14 dígitos numéricos")
        String cnpjFornecedor,

        @NotNull(message = "notaFiscalFornecedor é obrigatório")
        Long notaFiscalFornecedor,

        @NotNull(message = "idFilial é obrigatório")
        Long idFilial,

        @Min(value = 0, message = "qtdeItensNota deve ser maior ou igual a 0")
        Integer qtdeItensNota,

        @NotNull(message = "dataNf é obrigatória")
        @JsonFormat(pattern = "dd/MM/yyyy")
        LocalDate dataNf,

        @JsonFormat(pattern = "dd/MM/yyyy")
        LocalDate dataRecebimento,

        @JsonFormat(pattern = "dd/MM/yyyy")
        LocalDate dataEfetiva,

        @NotNull(message = "estorno é obrigatório")
        Boolean estorno,

        Long notaEntradaOriginal,

        Long notaFiscalOrigem,

        @NotNull(message = "tipoOperacao é obrigatório")
        Integer tipoOperacao,

        @NotEmpty(message = "itens não pode estar vazio")
        @Valid
        List<NotaFiscalItemRequest> itens

) {}

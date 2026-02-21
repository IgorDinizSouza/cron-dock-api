package com.agendamento.api.v1.domain.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.List;

public record PedidoRequest(

        @NotNull(message = "grupoEmpresarialId é obrigatório")
        Long grupoEmpresarialId,

        @NotNull(message = "idFilial é obrigatório")
        Long idFilial,

        @NotNull(message = "idFornecedor é obrigatório")
        Long idFornecedor,

        @NotNull(message = "idPedido é obrigatório")
        Long idPedido,

        @Min(value = 0, message = "qtdeItensPendentes deve ser maior ou igual a 0")
        Integer qtdeItensPendentes,

        Long filialRegional,

        @NotNull(message = "dataElaboracao é obrigatória")
        @JsonFormat(pattern = "dd/MM/yyyy")
        LocalDate dataElaboracao,

        @NotNull(message = "tipoOperacao é obrigatório")
        Integer tipoOperacao,

        @NotNull(message = "comprador é obrigatório")
        Long comprador,

        @NotNull(message = "prioritario é obrigatório")
        @Min(value = 0, message = "prioritario deve ser 0 ou 1")
        @Max(value = 1, message = "prioritario deve ser 0 ou 1")
        Integer prioritario,

        @NotNull(message = "paletizado é obrigatório")
        @Min(value = 0, message = "paletizado deve ser 0 ou 1")
        @Max(value = 1, message = "paletizado deve ser 0 ou 1")
        Integer paletizado,

        @NotNull(message = "tipoCarga é obrigatório")
        Integer tipoCarga,

        @NotNull(message = "status é obrigatório")
        Integer status,

        @NotEmpty(message = "itens não pode estar vazio")
        @Valid
        List<PedidoItemRequest> itens

) {}

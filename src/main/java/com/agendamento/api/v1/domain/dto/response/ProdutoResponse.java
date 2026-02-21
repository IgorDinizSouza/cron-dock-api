package com.agendamento.api.v1.domain.dto.response;

import com.agendamento.api.v1.domain.enumeration.Status;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record ProdutoResponse(
        Long grupoEmpresarialId,
        Long id,
        String descricao,
        String complemento,
        Integer lastro,
        BigDecimal altura,
        String peso,
        String pesoLiquido,
        Long composicao,
        Long compradorId,
        LocalDate dataCadastro,
        Status status,
        LocalDateTime dataCriacao
) {}
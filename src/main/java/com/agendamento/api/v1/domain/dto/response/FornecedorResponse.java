package com.agendamento.api.v1.domain.dto.response;

import com.agendamento.api.v1.domain.enumeration.Status;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record FornecedorResponse(
        Long id,
        Long grupoEmpresarialId,
        String cnpj,
        String razaoSocial,
        String cidade,
        String uf,
        LocalDate dataCadastro,
        Status status,
        LocalDateTime dataCriacao
) {}
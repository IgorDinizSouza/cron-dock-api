package com.agendamento.api.v1.domain.dto.response;

import com.agendamento.api.v1.domain.enumeration.Status;

import java.time.LocalDateTime;

public record CompradorResponse(
        Long grupoEmpresarialId,
        Long id,
        String descricao,
        Status status,
        LocalDateTime dataCriacao
) {}
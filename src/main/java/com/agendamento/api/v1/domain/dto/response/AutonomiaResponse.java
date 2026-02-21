package com.agendamento.api.v1.domain.dto.response;

import com.agendamento.api.v1.domain.enumeration.Status;

import java.time.LocalDateTime;

public record AutonomiaResponse(
        Long id,
        Long grupoEmpresarialId,
        Long filialId,
        Long produtoId,
        Integer autonomia,
        LocalDateTime dataCriacao,
        LocalDateTime dataAtualizacao
) {}

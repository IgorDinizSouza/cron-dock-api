package com.agendamento.api.v1.domain.mapper;

import com.agendamento.api.v1.domain.dto.response.AutonomiaResponse;
import com.agendamento.api.v1.domain.enumeration.Status;
import com.agendamento.api.v1.domain.model.AutonomiaProduto;

public final class AutonomiaMapper {

    private AutonomiaMapper() {}

    public static AutonomiaResponse toResponse(AutonomiaProduto a) {
        return new AutonomiaResponse(
                a.getId(),
                a.getGrupoEmpresarial().getId(),
                a.getFilial().getId(),
                a.getProduto().getId(),
                a.getAutonomia(),
                a.getDataCriacao(),
                a.getDataAtualizacao()
        );
    }
}

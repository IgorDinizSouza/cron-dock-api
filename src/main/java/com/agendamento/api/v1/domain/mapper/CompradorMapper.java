package com.agendamento.api.v1.domain.mapper;

import com.agendamento.api.v1.domain.dto.request.CompradorRequest;
import com.agendamento.api.v1.domain.dto.response.CompradorResponse;
import com.agendamento.api.v1.domain.enumeration.Status;
import com.agendamento.api.v1.domain.model.Comprador;
import com.agendamento.api.v1.domain.model.GrupoEmpresarial;

public final class CompradorMapper {

    private CompradorMapper() {}

    public static Comprador toEntity(CompradorRequest req, GrupoEmpresarial grupo) {
        return Comprador.builder()
                .id(req.id())
                .grupoEmpresarial(grupo)
                .descricao(req.descricao())
                .build();
    }

    public static CompradorResponse toResponse(Comprador e) {
        return new CompradorResponse(
                e.getGrupoEmpresarial().getId(),
                e.getId(),
                e.getDescricao(),
                Status.valueOf(e.getStatus().getCodigo()),
                e.getDataCriacao()
        );
    }
}
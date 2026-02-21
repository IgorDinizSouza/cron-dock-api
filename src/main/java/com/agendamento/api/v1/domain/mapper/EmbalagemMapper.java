package com.agendamento.api.v1.domain.mapper;

import com.agendamento.api.v1.domain.dto.request.EmbalagemRequest;
import com.agendamento.api.v1.domain.dto.response.EmbalagemResponse;
import com.agendamento.api.v1.domain.enumeration.Status;
import com.agendamento.api.v1.domain.model.Embalagem;
import com.agendamento.api.v1.domain.model.GrupoEmpresarial;
import com.agendamento.api.v1.domain.model.Produto;

public final class EmbalagemMapper {

    private EmbalagemMapper() {}

    public static Embalagem toEntity(EmbalagemRequest req, GrupoEmpresarial grupo, Produto produto) {
        return Embalagem.builder()
                .id(req.id())
                .grupoEmpresarial(grupo)
                .produto(produto)
                .digito(req.digito())
                .codigoBarra(req.codigoBarra())
                .sigla(req.sigla())
                .multiplicador1(req.multiplicador1())
                .multiplicador2(req.multiplicador2())
                .build();
    }

    public static EmbalagemResponse toResponse(Embalagem e) {
        return new EmbalagemResponse(
                e.getGrupoEmpresarial().getId(),
                e.getId(),
                e.getProduto().getId(),
                e.getDigito(),
                e.getCodigoBarra(),
                e.getSigla(),
                e.getMultiplicador1(),
                e.getMultiplicador2(),
                Status.valueOf(e.getStatus().getCodigo()),
                e.getDataCriacao()
        );
    }
}
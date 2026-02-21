package com.agendamento.api.v1.domain.mapper;

import com.agendamento.api.v1.domain.dto.request.ProdutoRequest;
import com.agendamento.api.v1.domain.dto.response.ProdutoResponse;
import com.agendamento.api.v1.domain.enumeration.Status;
import com.agendamento.api.v1.domain.model.Comprador;
import com.agendamento.api.v1.domain.model.GrupoEmpresarial;
import com.agendamento.api.v1.domain.model.Produto;

public final class ProdutoMapper {

    private ProdutoMapper() {}

    public static Produto toEntity(ProdutoRequest req, GrupoEmpresarial grupo, Comprador comprador) {
        return Produto.builder()
                .id(req.id())
                .grupoEmpresarial(grupo)
                .comprador(comprador)
                .descricao(req.descricao())
                .complemento(req.complemento())
                .lastro(req.lastro())
                .altura(req.altura())
                .peso(req.peso())
                .pesoLiquido(req.pesoLiquido())
                .composicao(req.composicao())
                .dataCadastro(req.dataCadastro())
                .build();
    }

    public static ProdutoResponse toResponse(Produto e) {
        return new ProdutoResponse(
                e.getGrupoEmpresarial().getId(),
                e.getId(),
                e.getDescricao(),
                e.getComplemento(),
                e.getLastro(),
                e.getAltura(),
                e.getPeso(),
                e.getPesoLiquido(),
                e.getComposicao(),
                e.getComprador() != null ? e.getComprador().getId() : null,
                e.getDataCadastro(),
                Status.valueOf(e.getStatus().getCodigo()),
                e.getDataCriacao()
        );
    }
}
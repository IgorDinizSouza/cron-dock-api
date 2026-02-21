package com.agendamento.api.v1.domain.mapper;

import com.agendamento.api.v1.domain.dto.request.FornecedorRequest;
import com.agendamento.api.v1.domain.dto.response.FornecedorResponse;
import com.agendamento.api.v1.domain.enumeration.Status;
import com.agendamento.api.v1.domain.model.Fornecedor;
import com.agendamento.api.v1.domain.model.GrupoEmpresarial;

public final class FornecedorMapper {

    private FornecedorMapper() {}

    public static Fornecedor toEntity(FornecedorRequest req, GrupoEmpresarial grupo) {
        return Fornecedor.builder()
                .grupoEmpresarial(grupo)
                .cnpj(req.cnpj())
                .razaoSocial(req.razaoSocial())
                .cidade(req.cidade())
                .uf(req.uf())
                .dataCadastro(req.dataCadastro())
                .build();
    }

    public static FornecedorResponse toResponse(Fornecedor e) {
        return new FornecedorResponse(
                e.getId(),
                e.getGrupoEmpresarial().getId(),
                e.getCnpj(),
                e.getRazaoSocial(),
                e.getCidade(),
                e.getUf(),
                e.getDataCadastro(),
                Status.valueOf(e.getStatus().getCodigo()),
                e.getDataCriacao()
        );
    }
}
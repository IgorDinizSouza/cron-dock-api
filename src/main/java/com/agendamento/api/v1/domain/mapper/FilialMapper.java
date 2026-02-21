package com.agendamento.api.v1.domain.mapper;

import com.agendamento.api.v1.domain.dto.request.FilialRequest;
import com.agendamento.api.v1.domain.dto.response.FilialResponse;
import com.agendamento.api.v1.domain.enumeration.Status;
import com.agendamento.api.v1.domain.model.Filial;
import com.agendamento.api.v1.domain.model.GrupoEmpresarial;

public final class FilialMapper {

    private FilialMapper() {}

    public static Filial toEntity(FilialRequest req, GrupoEmpresarial grupo) {
        return Filial.builder()
                .id(req.id())
                .grupoEmpresarial(grupo)
                .descricao(req.descricao())
                .cnpj(req.cnpj())
                .endereco(req.endereco())
                .bairro(req.bairro())
                .codigoIbgeCidade(req.codigoIbgeCidade())
                .uf(req.uf())
                .cep(req.cep())
                .cd(req.cd())
                .wms(req.wms())
                .flagRegional(req.flagRegional())
                .descricaoRegional(req.descricaoRegional())
                .build();
    }

    public static FilialResponse toResponse(Filial e) {
        return new FilialResponse(
                e.getGrupoEmpresarial().getId(),
                e.getId(),
                e.getDescricao(),
                e.getCnpj(),
                e.getEndereco(),
                e.getBairro(),
                e.getCodigoIbgeCidade(),
                e.getUf(),
                e.getCep(),
                e.getCd(),
                e.getWms(),
                e.getFlagRegional(),
                e.getDescricaoRegional(),
                Status.valueOf(e.getStatus().getCodigo()),
                e.getDataCriacao()
        );
    }
}

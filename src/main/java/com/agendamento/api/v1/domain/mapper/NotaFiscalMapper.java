package com.agendamento.api.v1.domain.mapper;


import com.agendamento.api.v1.domain.dto.response.NotaFiscalItemResponse;
import com.agendamento.api.v1.domain.dto.response.NotaFiscalResponse;
import com.agendamento.api.v1.domain.enumeration.Status;
import com.agendamento.api.v1.domain.model.NotaFiscal;
import com.agendamento.api.v1.domain.model.NotaFiscalItem;

import java.util.List;

public final class NotaFiscalMapper {

    private NotaFiscalMapper() {}

    public static NotaFiscalItemResponse toItemResponse(NotaFiscalItem i) {
        return new NotaFiscalItemResponse(
                i.getId(),
                i.getFilial().getId(),
                i.getIdPedido(),
                i.getProduto().getId(),
                i.getEmbalagem().getId(),
                i.getQtdeReceb()
        );
    }

    public static NotaFiscalResponse toResponse(NotaFiscal nf) {
        List<NotaFiscalItemResponse> itens = nf.getItens().stream()
                .map(NotaFiscalMapper::toItemResponse)
                .toList();

        return new NotaFiscalResponse(
                nf.getId(),
                nf.getGrupoEmpresarial().getId(),
                nf.getFilial().getId(),
                nf.getFornecedor().getId(),
                nf.getFornecedor().getCnpj(),
                nf.getNotaFiscalFornecedor(),
                nf.getQtdeItensNota(),
                nf.getDataNf(),
                nf.getDataRecebimento(),
                nf.getDataEfetiva(),
                nf.getEstorno(),
                nf.getNotaEntradaOriginal(),
                nf.getNotaFiscalOrigem(),
                nf.getTipoOperacao(),
                Status.valueOf(nf.getStatus().getCodigo()),
                nf.getDataCriacao(),
                itens
        );
    }
}
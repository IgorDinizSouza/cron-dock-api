package com.agendamento.api.v1.domain.mapper;

import com.agendamento.api.v1.domain.dto.response.PedidoItemResponse;
import com.agendamento.api.v1.domain.dto.response.PedidoResponse;
import com.agendamento.api.v1.domain.enumeration.Status;
import com.agendamento.api.v1.domain.model.Pedido;
import com.agendamento.api.v1.domain.model.PedidoItem;

import java.util.List;

public final class PedidoMapper {

    private PedidoMapper() {}

    public static PedidoItemResponse toItemResponse(PedidoItem i) {
        return new PedidoItemResponse(
                i.getId(),
                i.getFilial().getId(),
                i.getSequencia(),
                i.getProduto().getId(),
                i.getEmbalagem().getId(),
                i.getDataEntrega(),
                i.getQtdPedida(),
                i.getQtdRecebida(),
                i.getCargaPalet(),
                i.getAbc(),
                i.getParticipacaoItem()
        );
    }

    public static PedidoResponse toResponse(Pedido p) {
        List<PedidoItemResponse> itens = p.getItens().stream()
                .map(PedidoMapper::toItemResponse)
                .toList();

        return new PedidoResponse(
                p.getId(),
                p.getGrupoEmpresarial().getId(),
                p.getFilial().getId(),
                p.getFornecedor().getId(),
                p.getIdPedido(),
                p.getQtdeItensPendentes(),
                p.getFilialRegional(),
                p.getDataElaboracao(),
                p.getTipoOperacao(),
                p.getComprador().getId(),
                p.getPrioritario(),
                p.getPaletizado(),
                p.getTipoCarga(),
                p.getStatus(),
                p.getDataCriacao(),
                itens
        );
    }
}

package com.agendamento.api.v1.domain.dto.response;

import com.agendamento.api.v1.domain.enumeration.Status;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponse(
        Long id,
        Long grupoEmpresarialId,
        Long filialId,
        Long fornecedorId,
        Long idPedido,
        Integer qtdeItensPendentes,
        Long filialRegional,
        LocalDate dataElaboracao,
        Integer tipoOperacao,
        Long compradorId,
        Integer prioritario,
        Integer paletizado,
        Integer tipoCarga,
        Integer status,
        LocalDateTime dataCriacao,
        List<PedidoItemResponse> itens
) {}

package com.agendamento.api.v1.domain.dto.response;


import com.agendamento.api.v1.domain.enumeration.Status;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record NotaFiscalResponse(
        Long id,
        Long grupoEmpresarialId,
        Long filialId,
        Long fornecedorId,
        String cnpjFornecedor,
        Long notaFiscalFornecedor,
        Integer qtdeItensNota,
        LocalDate dataNf,
        LocalDate dataRecebimento,
        LocalDate dataEfetiva,
        Boolean estorno,
        Long notaEntradaOriginal,
        Long notaFiscalOrigem,
        Integer tipoOperacao,
        Status status,
        LocalDateTime dataCriacao,
        List<NotaFiscalItemResponse> itens
) {}
package com.agendamento.api.v1.service;

import com.agendamento.api.v1.domain.dto.request.NotaFiscalItemRequest;
import com.agendamento.api.v1.domain.dto.request.NotaFiscalRequest;
import com.agendamento.api.v1.domain.enumeration.Status;
import com.agendamento.api.v1.exception.ResourceNotFoundException;
import com.agendamento.api.v1.domain.model.*;
import com.agendamento.api.v1.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotaFiscalService {

    private final NotaFiscalRepository notaFiscalRepository;

    private final GrupoEmpresarialRepository grupoRepository;
    private final FilialRepository filialRepository;
    private final FornecedorRepository fornecedorRepository;
    private final ProdutoRepository produtoRepository;
    private final EmbalagemRepository embalagemRepository;

    private final PedidoRepository pedidoRepository;

    @Transactional(readOnly = true)
    public NotaFiscal buscarPorId(Long id) {
        return notaFiscalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Nota fiscal não encontrada. id=" + id));
    }

    @Transactional(readOnly = true)
    public List<NotaFiscal> listar(Long grupoEmpresarialId, Long filialId) {
        if (filialId != null) return notaFiscalRepository.findByFilialId(filialId);
        if (grupoEmpresarialId != null) return notaFiscalRepository.findByGrupoEmpresarialId(grupoEmpresarialId);
        return notaFiscalRepository.findAll();
    }

    private GrupoEmpresarial getGrupo(Long id) {
        return grupoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Grupo empresarial não encontrado. id=" + id));
    }

    private Filial getFilialDoGrupo(Long grupoId, Long filialId) {
        Filial f = filialRepository.findById(filialId)
                .orElseThrow(() -> new ResourceNotFoundException("Filial não encontrada. id=" + filialId));
        if (!f.getGrupoEmpresarial().getId().equals(grupoId)) {
            throw new IllegalArgumentException("Filial não pertence ao grupo empresarial informado.");
        }
        return f;
    }

    private Fornecedor getFornecedorDoGrupoPorCnpj(Long grupoId, String cnpj) {
        if (cnpj == null || cnpj.isBlank())
            throw new IllegalArgumentException("cnpjFornecedor é obrigatório.");

        return fornecedorRepository.findByGrupoEmpresarialIdAndCnpj(grupoId, cnpj)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Fornecedor não encontrado para este grupo empresarial. grupoEmpresarialId=" + grupoId + ", cnpj=" + cnpj
                ));
    }

    private Produto getProdutoDoGrupo(Long grupoId, Long produtoId) {
        Produto p = produtoRepository.findById(produtoId)
                .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado. id=" + produtoId));
        if (!p.getGrupoEmpresarial().getId().equals(grupoId)) {
            throw new IllegalArgumentException("Produto não pertence ao grupo empresarial informado.");
        }
        return p;
    }

    private Embalagem getEmbalagemDoGrupoEProduto(Long grupoId, Long produtoId, Long embalagemId) {
        Embalagem e = embalagemRepository.findById(embalagemId)
                .orElseThrow(() -> new ResourceNotFoundException("Embalagem não encontrada. id=" + embalagemId));

        if (!e.getGrupoEmpresarial().getId().equals(grupoId)) {
            throw new IllegalArgumentException("Embalagem não pertence ao grupo empresarial informado.");
        }
        if (!e.getProduto().getId().equals(produtoId)) {
            throw new IllegalArgumentException("Embalagem não pertence ao produto informado.");
        }
        return e;
    }

    private void validarPedidoExiste(Long grupoId, Long filialId, Long idPedido) {
        if (idPedido == null) return;
        pedidoRepository.findByGrupoEmpresarialIdAndFilialIdAndIdPedido(grupoId, filialId, idPedido)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Pedido não encontrado para esta filial/grupo. grupoEmpresarialId=" + grupoId
                                + ", filialId=" + filialId + ", idPedido=" + idPedido
                ));
    }

    @Transactional
    public NotaFiscal criar(NotaFiscalRequest req) {
        if (req.grupoEmpresarialId() == null)
            throw new IllegalArgumentException("grupoEmpresarialId é obrigatório.");

        if (req.id() == null)
            throw new IllegalArgumentException("id é obrigatório.");

        if (req.idFilial() == null)
            throw new IllegalArgumentException("idFilial é obrigatório.");

        if (req.notaFiscalFornecedor() == null)
            throw new IllegalArgumentException("notaFiscalFornecedor é obrigatório.");

        Long grupoId = req.grupoEmpresarialId();

        notaFiscalRepository.findByGrupoEmpresarialIdAndFilialIdAndNotaFiscalFornecedor(grupoId, req.idFilial(), req.notaFiscalFornecedor())
                .ifPresent(nf -> { throw new IllegalArgumentException("Já existe nota fiscal com este número para esta filial."); });

        GrupoEmpresarial grupo = getGrupo(grupoId);
        Filial filial = getFilialDoGrupo(grupoId, req.idFilial());
        Fornecedor fornecedor = getFornecedorDoGrupoPorCnpj(grupoId, req.cnpjFornecedor());

        NotaFiscal nf = NotaFiscal.builder()
                .id(req.id())
                .grupoEmpresarial(grupo)
                .filial(filial)
                .fornecedor(fornecedor)
                .notaFiscalFornecedor(req.notaFiscalFornecedor())
                .qtdeItensNota(req.qtdeItensNota())
                .dataNf(req.dataNf())
                .dataRecebimento(req.dataRecebimento())
                .dataEfetiva(req.dataEfetiva())
                .estorno(req.estorno() != null ? req.estorno() : false)
                .notaEntradaOriginal(req.notaEntradaOriginal())
                .notaFiscalOrigem(req.notaFiscalOrigem())
                .tipoOperacao(req.tipoOperacao())
                .status(Status.valueOf(Status.ATIVO.getCodigo()))
                .build();

        if (req.itens() != null) {
            for (NotaFiscalItemRequest itemReq : req.itens()) {
                nf.getItens().add(montarItem(nf, grupoId, itemReq));
            }
        }

        return notaFiscalRepository.save(nf);
    }

    private NotaFiscalItem montarItem(NotaFiscal nf, Long grupoId, NotaFiscalItemRequest itemReq) {
        if (itemReq.idFilial() == null)
            throw new IllegalArgumentException("Item.filial é obrigatório.");

        if (itemReq.idProduto() == null)
            throw new IllegalArgumentException("Item.idProduto é obrigatório.");

        if (itemReq.idEmbalagem() == null)
            throw new IllegalArgumentException("Item.idEmbalagem é obrigatório.");

        Filial filialItem = getFilialDoGrupo(grupoId, itemReq.idFilial());

        validarPedidoExiste(grupoId, filialItem.getId(), itemReq.idPedido());

        Produto produto = getProdutoDoGrupo(grupoId, itemReq.idProduto());
        Embalagem embalagem = getEmbalagemDoGrupoEProduto(grupoId, produto.getId(), itemReq.idEmbalagem());

        return NotaFiscalItem.builder()
                .notaFiscal(nf)
                .filial(filialItem)
                .idPedido(itemReq.idPedido())
                .produto(produto)
                .embalagem(embalagem)
                .qtdeReceb(itemReq.qtdeReceb())
                .build();
    }

    @Transactional
    public NotaFiscal atualizar(Long id, NotaFiscalRequest req) {
        NotaFiscal atual = buscarPorId(id);
        Long grupoId = atual.getGrupoEmpresarial().getId();

        if (req.notaFiscalFornecedor() != null) atual.setNotaFiscalFornecedor(req.notaFiscalFornecedor());
        if (req.qtdeItensNota() != null) atual.setQtdeItensNota(req.qtdeItensNota());
        if (req.dataNf() != null) atual.setDataNf(req.dataNf());
        if (req.dataRecebimento() != null) atual.setDataRecebimento(req.dataRecebimento());
        if (req.dataEfetiva() != null) atual.setDataEfetiva(req.dataEfetiva());
        if (req.estorno() != null) atual.setEstorno(req.estorno());
        if (req.notaEntradaOriginal() != null) atual.setNotaEntradaOriginal(req.notaEntradaOriginal());
        if (req.notaFiscalOrigem() != null) atual.setNotaFiscalOrigem(req.notaFiscalOrigem());
        if (req.tipoOperacao() != null) atual.setTipoOperacao(req.tipoOperacao());

        if (req.cnpjFornecedor() != null && !req.cnpjFornecedor().isBlank()) {
            atual.setFornecedor(getFornecedorDoGrupoPorCnpj(grupoId, req.cnpjFornecedor()));
        }

        if (req.itens() != null) {
            atual.getItens().clear();
            for (NotaFiscalItemRequest itemReq : req.itens()) {
                atual.getItens().add(montarItem(atual, grupoId, itemReq));
            }
        }

        return notaFiscalRepository.save(atual);
    }

    @Transactional
    public NotaFiscal alterarStatus(Long id, Status status) {
        NotaFiscal atual = buscarPorId(id);
        atual.setStatus(
                Status.valueOf(status.getCodigo())
        );

        return notaFiscalRepository.save(atual);
    }

    @Transactional
    public void deletar(Long id) {
        NotaFiscal atual = buscarPorId(id);
        notaFiscalRepository.delete(atual);
    }
}
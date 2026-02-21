package com.agendamento.api.v1.service;

import com.agendamento.api.v1.domain.dto.request.PedidoItemRequest;
import com.agendamento.api.v1.domain.dto.request.PedidoRequest;
import com.agendamento.api.v1.exception.ResourceNotFoundException;
import com.agendamento.api.v1.domain.model.*;
import com.agendamento.api.v1.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PedidoService {

    private final PedidoRepository pedidoRepository;

    private final GrupoEmpresarialRepository grupoRepository;
    private final FilialRepository filialRepository;
    private final FornecedorRepository fornecedorRepository;
    private final CompradorRepository compradorRepository;
    private final ProdutoRepository produtoRepository;
    private final EmbalagemRepository embalagemRepository;

    @Transactional(readOnly = true)
    public Pedido buscarPorId(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado. id=" + id));
    }

    @Transactional(readOnly = true)
    public List<Pedido> listar(Long grupoEmpresarialId, Long filialId) {
        if (filialId != null) return pedidoRepository.findByFilialId(filialId);
        if (grupoEmpresarialId != null) return pedidoRepository.findByGrupoEmpresarialId(grupoEmpresarialId);
        return pedidoRepository.findAll();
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

    private Fornecedor getFornecedorDoGrupo(Long grupoId, Long fornecedorId) {
        Fornecedor f = fornecedorRepository.findById(fornecedorId)
                .orElseThrow(() -> new ResourceNotFoundException("Fornecedor não encontrado. id=" + fornecedorId));
        if (!f.getGrupoEmpresarial().getId().equals(grupoId)) {
            throw new IllegalArgumentException("Fornecedor não pertence ao grupo empresarial informado.");
        }
        return f;
    }

    private Comprador getCompradorDoGrupo(Long grupoId, Long compradorId) {
        return compradorRepository.findByGrupoEmpresarialIdAndId(grupoId, compradorId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Comprador não encontrado para este grupo empresarial. grupoEmpresarialId=" + grupoId + ", compradorId=" + compradorId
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

    @Transactional
    public Pedido criar(PedidoRequest req) {
        if (req.grupoEmpresarialId() == null) throw new IllegalArgumentException("grupoEmpresarialId é obrigatório.");
        if (req.idFilial() == null) throw new IllegalArgumentException("idFilial é obrigatório.");
        if (req.idFornecedor() == null) throw new IllegalArgumentException("idFornecedor é obrigatório.");
        if (req.idPedido() == null) throw new IllegalArgumentException("idPedido é obrigatório.");
        if (req.comprador() == null) throw new IllegalArgumentException("comprador é obrigatório.");

        Long grupoId = req.grupoEmpresarialId();

        pedidoRepository.findByGrupoEmpresarialIdAndFilialIdAndIdPedido(grupoId, req.idFilial(), req.idPedido())
                .ifPresent(p -> { throw new IllegalArgumentException("Já existe pedido com este número para a filial."); });

        GrupoEmpresarial grupo = getGrupo(grupoId);
        Filial filial = getFilialDoGrupo(grupoId, req.idFilial());
        Fornecedor fornecedor = getFornecedorDoGrupo(grupoId, req.idFornecedor());
        Comprador comprador = getCompradorDoGrupo(grupoId, req.comprador());

        Pedido pedido = Pedido.builder()
                .grupoEmpresarial(grupo)
                .filial(filial)
                .fornecedor(fornecedor)
                .idPedido(req.idPedido())
                .qtdeItensPendentes(req.qtdeItensPendentes())
                .filialRegional(req.filialRegional())
                .dataElaboracao(req.dataElaboracao())
                .tipoOperacao(req.tipoOperacao())
                .comprador(comprador)
                .prioritario(req.prioritario())
                .paletizado(req.paletizado())
                .tipoCarga(req.tipoCarga())
                .status(req.status())
                .build();

        if (req.itens() != null) {
            for (PedidoItemRequest itemReq : req.itens()) {
                PedidoItem item = montarItem(pedido, grupoId, itemReq);
                pedido.getItens().add(item);
            }
        }

        return pedidoRepository.save(pedido);
    }

    private PedidoItem montarItem(Pedido pedido, Long grupoId, PedidoItemRequest itemReq) {
        if (itemReq.sequencia() == null) throw new IllegalArgumentException("Item.sequencia é obrigatório.");
        if (itemReq.filial() == null) throw new IllegalArgumentException("Item.filial é obrigatório.");
        if (itemReq.idProduto() == null) throw new IllegalArgumentException("Item.idProduto é obrigatório.");
        if (itemReq.idEmbalagem() == null) throw new IllegalArgumentException("Item.idEmbalagem é obrigatório.");

        Filial filialItem = getFilialDoGrupo(grupoId, itemReq.filial());
        Produto produto = getProdutoDoGrupo(grupoId, itemReq.idProduto());
        Embalagem embalagem = getEmbalagemDoGrupoEProduto(grupoId, produto.getId(), itemReq.idEmbalagem());

        return PedidoItem.builder()
                .pedido(pedido)
                .filial(filialItem)
                .sequencia(itemReq.sequencia())
                .produto(produto)
                .embalagem(embalagem)
                .dataEntrega(itemReq.dataEntrega())
                .qtdPedida(itemReq.qtdPedida())
                .qtdRecebida(itemReq.qtdRecebida())
                .cargaPalet(itemReq.cargaPalet())
                .abc(itemReq.abc())
                .participacaoItem(itemReq.participacaotem())
                .build();
    }

    @Transactional
    public Pedido atualizar(Long id, PedidoRequest req) {
        Pedido atual = buscarPorId(id);
        Long grupoId = atual.getGrupoEmpresarial().getId();

        if (req.qtdeItensPendentes() != null) atual.setQtdeItensPendentes(req.qtdeItensPendentes());
        if (req.filialRegional() != null) atual.setFilialRegional(req.filialRegional());
        if (req.dataElaboracao() != null) atual.setDataElaboracao(req.dataElaboracao());
        if (req.tipoOperacao() != null) atual.setTipoOperacao(req.tipoOperacao());
        if (req.prioritario() != null) atual.setPrioritario(req.prioritario());
        if (req.paletizado() != null) atual.setPaletizado(req.paletizado());
        if (req.tipoCarga() != null) atual.setTipoCarga(req.tipoCarga());

        if (req.idFornecedor() != null) atual.setFornecedor(getFornecedorDoGrupo(grupoId, req.idFornecedor()));
        if (req.comprador() != null) atual.setComprador(getCompradorDoGrupo(grupoId, req.comprador()));

        if (req.itens() != null) {
            atual.getItens().clear();
            for (PedidoItemRequest itemReq : req.itens()) {
                atual.getItens().add(montarItem(atual, grupoId, itemReq));
            }
        }

        return pedidoRepository.save(atual);
    }

    @Transactional
    public Pedido alterarStatusPedido(Long grupoEmpresarialId, Long id, Integer statusPedido) {

        if (statusPedido == null || statusPedido < 0) {
            throw new IllegalArgumentException("statusPedido deve ser maior ou igual a 0.");
        }

        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado. id=" + id));

        Long grupoDoPedido = pedido.getGrupoEmpresarial().getId();
        if (!grupoDoPedido.equals(grupoEmpresarialId)) {
            throw new ResourceNotFoundException(
                    "Pedido não encontrado para o grupo informado. grupoEmpresarialId=" + grupoEmpresarialId + ", id=" + id
            );
        }

        pedido.setStatus(statusPedido);
        return pedidoRepository.save(pedido);
    }

    @Transactional
    public void deletar(Long id) {
        Pedido atual = buscarPorId(id);
        pedidoRepository.delete(atual);
    }
}

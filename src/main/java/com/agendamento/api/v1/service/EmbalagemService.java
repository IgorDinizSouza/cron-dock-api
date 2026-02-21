package com.agendamento.api.v1.service;

import com.agendamento.api.v1.domain.enumeration.Status;
import com.agendamento.api.v1.exception.ResourceNotFoundException;
import com.agendamento.api.v1.domain.model.Embalagem;
import com.agendamento.api.v1.domain.model.GrupoEmpresarial;
import com.agendamento.api.v1.domain.model.Produto;
import com.agendamento.api.v1.repository.EmbalagemRepository;
import com.agendamento.api.v1.repository.GrupoEmpresarialRepository;
import com.agendamento.api.v1.repository.ProdutoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmbalagemService {

    private final EmbalagemRepository embalagemRepository;
    private final GrupoEmpresarialRepository grupoRepository;
    private final ProdutoRepository produtoRepository;

    @Transactional(readOnly = true)
    public GrupoEmpresarial buscarGrupo(Long grupoEmpresarialId) {
        return grupoRepository.findById(grupoEmpresarialId)
                .orElseThrow(() -> new ResourceNotFoundException("Grupo empresarial não encontrado. id=" + grupoEmpresarialId));
    }

    @Transactional(readOnly = true)
    public Produto buscarProdutoDoGrupo(Long grupoEmpresarialId, Long produtoId) {
        Produto p = produtoRepository.findById(produtoId)
                .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado. id=" + produtoId));

        if (!p.getGrupoEmpresarial().getId().equals(grupoEmpresarialId)) {
            throw new IllegalArgumentException("Produto não pertence ao grupo empresarial informado.");
        }
        return p;
    }

    @Transactional(readOnly = true)
    public List<Embalagem> listar(Long grupoEmpresarialId, Long produtoId) {
        if (produtoId != null) return embalagemRepository.findByProdutoId(produtoId);
        if (grupoEmpresarialId != null) return embalagemRepository.findByGrupoEmpresarialId(grupoEmpresarialId);
        return embalagemRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Embalagem buscarPorId(Long id) {
        return embalagemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Embalagem não encontrada. id=" + id));
    }

    @Transactional
    public Embalagem criar(Embalagem novo) {
        if (novo.getId() == null) throw new IllegalArgumentException("O campo 'id' é obrigatório.");

        if (novo.getGrupoEmpresarial() == null || novo.getGrupoEmpresarial().getId() == null)
            throw new IllegalArgumentException("O campo 'grupoEmpresarialId' é obrigatório.");

        if (novo.getProduto() == null || novo.getProduto().getId() == null)
            throw new IllegalArgumentException("O campo 'idProduto' é obrigatório.");

        Long grupoId = novo.getGrupoEmpresarial().getId();

        buscarGrupo(grupoId);

        Produto produto = buscarProdutoDoGrupo(grupoId, novo.getProduto().getId());
        novo.setProduto(produto);

        if (embalagemRepository.findById(novo.getId()).isPresent()) {
            throw new IllegalArgumentException("Já existe embalagem com este id.");
        }

        if (novo.getStatus() == null)
            novo.setStatus(
                    Status.valueOf(Status.ATIVO.getCodigo())
            );
        return embalagemRepository.save(novo);
    }

    @Transactional
    public Embalagem atualizar(Long id, Embalagem dados) {
        Embalagem atual = buscarPorId(id);

        if (dados.getGrupoEmpresarial() != null && dados.getGrupoEmpresarial().getId() != null) {
            Long novoGrupoId = dados.getGrupoEmpresarial().getId();
            Long atualGrupoId = atual.getGrupoEmpresarial().getId();
            if (!novoGrupoId.equals(atualGrupoId)) {
                throw new IllegalArgumentException("Não é permitido alterar o grupo empresarial da embalagem.");
            }
        }

        if (dados.getProduto() != null && dados.getProduto().getId() != null) {
            Long grupoId = atual.getGrupoEmpresarial().getId();
            Produto produto = buscarProdutoDoGrupo(grupoId, dados.getProduto().getId());
            atual.setProduto(produto);
        }

        if (dados.getDigito() != null) atual.setDigito(dados.getDigito());
        if (dados.getCodigoBarra() != null) atual.setCodigoBarra(dados.getCodigoBarra());
        if (dados.getSigla() != null) atual.setSigla(dados.getSigla());
        if (dados.getMultiplicador1() != null) atual.setMultiplicador1(dados.getMultiplicador1());
        if (dados.getMultiplicador2() != null) atual.setMultiplicador2(dados.getMultiplicador2());

        return embalagemRepository.save(atual);
    }

    @Transactional
    public Embalagem alterarStatus(Long id, Status status) {
        Embalagem atual = buscarPorId(id);
        atual.setStatus(
            Status.valueOf(status.getCodigo())
        );
        return embalagemRepository.save(atual);
    }

    @Transactional
    public void deletar(Long id) {
        Embalagem atual = buscarPorId(id);
        embalagemRepository.delete(atual);
    }
}
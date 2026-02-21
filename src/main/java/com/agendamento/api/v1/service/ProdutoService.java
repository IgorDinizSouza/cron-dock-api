package com.agendamento.api.v1.service;

import com.agendamento.api.v1.domain.enumeration.Status;
import com.agendamento.api.v1.exception.ResourceNotFoundException;
import com.agendamento.api.v1.domain.model.Comprador;
import com.agendamento.api.v1.domain.model.GrupoEmpresarial;
import com.agendamento.api.v1.domain.model.Produto;
import com.agendamento.api.v1.repository.CompradorRepository;
import com.agendamento.api.v1.repository.GrupoEmpresarialRepository;
import com.agendamento.api.v1.repository.ProdutoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProdutoService {

    private final ProdutoRepository produtoRepository;
    private final GrupoEmpresarialRepository grupoRepository;
    private final CompradorRepository compradorRepository;

    @Transactional(readOnly = true)
    public GrupoEmpresarial buscarGrupo(Long grupoEmpresarialId) {
        return grupoRepository.findById(grupoEmpresarialId)
                .orElseThrow(() -> new ResourceNotFoundException("Grupo empresarial não encontrado. id=" + grupoEmpresarialId));
    }

    @Transactional(readOnly = true)
    public Comprador buscarCompradorDoGrupo(Long grupoEmpresarialId, Long compradorId) {
        return compradorRepository.findByGrupoEmpresarialIdAndId(grupoEmpresarialId, compradorId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Comprador não encontrado para este grupo empresarial. grupoEmpresarialId="
                                + grupoEmpresarialId + ", compradorId=" + compradorId
                ));
    }


    @Transactional(readOnly = true)
    public List<Produto> listar(Long grupoEmpresarialId) {
        if (grupoEmpresarialId == null) return produtoRepository.findAll();
        return produtoRepository.findByGrupoEmpresarialId(grupoEmpresarialId);
    }

    @Transactional(readOnly = true)
    public Produto buscarPorId(Long id) {
        return produtoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado. id=" + id));
    }

    @Transactional
    public Produto criar(Produto novo) {
        if (novo.getId() == null)
            throw new IllegalArgumentException("O campo 'id' é obrigatório.");

        if (novo.getGrupoEmpresarial() == null || novo.getGrupoEmpresarial().getId() == null)
            throw new IllegalArgumentException("O campo 'grupoEmpresarialId' é obrigatório.");

        if (novo.getDescricao() == null || novo.getDescricao().isBlank())
            throw new IllegalArgumentException("O campo 'descricao' é obrigatório.");

        buscarGrupo(novo.getGrupoEmpresarial().getId());

        if (produtoRepository.findById(novo.getId()).isPresent()) {
            throw new IllegalArgumentException("Já existe produto com este id.");
        }

        if (novo.getStatus() == null)
            novo.setStatus(
                    Status.valueOf(Status.ATIVO.getCodigo())
            );

        return produtoRepository.save(novo);
    }

    @Transactional
    public Produto atualizar(Long id, Produto dados) {
        Produto atual = buscarPorId(id);

        if (dados.getGrupoEmpresarial() != null && dados.getGrupoEmpresarial().getId() != null) {
            Long novoGrupoId = dados.getGrupoEmpresarial().getId();
            Long atualGrupoId = atual.getGrupoEmpresarial().getId();

            if (!novoGrupoId.equals(atualGrupoId)) {
                throw new IllegalArgumentException("Não é permitido alterar o grupo empresarial do produto.");
            }
        }

        if (dados.getDescricao() != null && !dados.getDescricao().isBlank()) atual.setDescricao(dados.getDescricao());
        if (dados.getComplemento() != null) atual.setComplemento(dados.getComplemento());
        if (dados.getLastro() != null) atual.setLastro(dados.getLastro());
        if (dados.getAltura() != null) atual.setAltura(dados.getAltura());
        if (dados.getPeso() != null) atual.setPeso(dados.getPeso());
        if (dados.getPesoLiquido() != null) atual.setPesoLiquido(dados.getPesoLiquido());
        if (dados.getComposicao() != null) atual.setComposicao(dados.getComposicao());
        if (dados.getDataCadastro() != null) atual.setDataCadastro(dados.getDataCadastro());

        atual.setComprador(dados.getComprador());

        return produtoRepository.save(atual);
    }

    @Transactional
    public Produto alterarStatus(Long id, Status status) {
        Produto atual = buscarPorId(id);
        atual.setStatus(
                Status.valueOf(status.getCodigo())
        );
        return produtoRepository.save(atual);
    }

    @Transactional
    public void deletar(Long id) {
        Produto atual = buscarPorId(id);
        produtoRepository.delete(atual);
    }
}
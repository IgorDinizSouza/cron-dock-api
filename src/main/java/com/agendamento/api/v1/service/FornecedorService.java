package com.agendamento.api.v1.service;

import com.agendamento.api.v1.domain.enumeration.Status;
import com.agendamento.api.v1.exception.ResourceNotFoundException;
import com.agendamento.api.v1.domain.model.Fornecedor;
import com.agendamento.api.v1.domain.model.GrupoEmpresarial;
import com.agendamento.api.v1.repository.FornecedorRepository;
import com.agendamento.api.v1.repository.GrupoEmpresarialRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FornecedorService {

    private final FornecedorRepository fornecedorRepository;
    private final GrupoEmpresarialRepository grupoRepository;

    @Transactional(readOnly = true)
    public List<Fornecedor> listar(Long grupoEmpresarialId) {
        if (grupoEmpresarialId == null) return fornecedorRepository.findAll();
        return fornecedorRepository.findByGrupoEmpresarialId(grupoEmpresarialId);
    }

    @Transactional(readOnly = true)
    public Fornecedor buscarPorId(Long id) {
        return fornecedorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fornecedor não encontrado. id=" + id));
    }

    @Transactional(readOnly = true)
    public GrupoEmpresarial buscarGrupo(Long grupoEmpresarialId) {
        return grupoRepository.findById(grupoEmpresarialId)
                .orElseThrow(() -> new ResourceNotFoundException("Grupo empresarial não encontrado. id=" + grupoEmpresarialId));
    }

    @Transactional
    public Fornecedor criar(Fornecedor novo) {
        if (novo.getGrupoEmpresarial() == null || novo.getGrupoEmpresarial().getId() == null)
            throw new IllegalArgumentException("O campo 'grupoEmpresarialId' é obrigatório.");
        if (novo.getCnpj() == null || novo.getCnpj().isBlank())
            throw new IllegalArgumentException("O campo 'cnpj' é obrigatório.");
        if (novo.getRazaoSocial() == null || novo.getRazaoSocial().isBlank())
            throw new IllegalArgumentException("O campo 'razaoSocial' é obrigatório.");

        Long grupoId = novo.getGrupoEmpresarial().getId();
        buscarGrupo(grupoId);

        fornecedorRepository.findByGrupoEmpresarialIdAndCnpj(grupoId, novo.getCnpj())
                .ifPresent(f -> { throw new IllegalArgumentException("Já existe fornecedor com este CNPJ neste grupo empresarial."); });

        if (novo.getStatus() == null)
            novo.setStatus(
                    Status.valueOf(Status.ATIVO.getCodigo())
            );

        return fornecedorRepository.save(novo);
    }

    @Transactional
    public Fornecedor atualizar(Long id, Fornecedor dados) {
        Fornecedor atual = buscarPorId(id);

        if (dados.getGrupoEmpresarial() != null && dados.getGrupoEmpresarial().getId() != null) {
            Long novoGrupoId = dados.getGrupoEmpresarial().getId();
            Long atualGrupoId = atual.getGrupoEmpresarial().getId();
            if (!novoGrupoId.equals(atualGrupoId)) {
                throw new IllegalArgumentException("Não é permitido alterar o grupo empresarial do fornecedor.");
            }
        }

        if (dados.getRazaoSocial() != null && !dados.getRazaoSocial().isBlank()) {
            atual.setRazaoSocial(dados.getRazaoSocial());
        }

        if (dados.getCnpj() != null && !dados.getCnpj().isBlank()) {
            String cnpjNovo = dados.getCnpj();
            String cnpjAtual = atual.getCnpj();

            if (!cnpjNovo.equals(cnpjAtual)) {
                Long grupoId = atual.getGrupoEmpresarial().getId();
                fornecedorRepository.findByGrupoEmpresarialIdAndCnpj(grupoId, cnpjNovo)
                        .ifPresent(f -> { throw new IllegalArgumentException("Já existe fornecedor com este CNPJ neste grupo empresarial."); });
                atual.setCnpj(cnpjNovo);
            }
        }

        if (dados.getCidade() != null) atual.setCidade(dados.getCidade());
        if (dados.getUf() != null) atual.setUf(dados.getUf());
        if (dados.getDataCadastro() != null) atual.setDataCadastro(dados.getDataCadastro());

        return fornecedorRepository.save(atual);
    }

    @Transactional
    public Fornecedor alterarStatus(Long id, Status status) {
        Fornecedor atual = buscarPorId(id);
        atual.setStatus(
                Status.valueOf(Status.ATIVO.getCodigo())
        );
        return fornecedorRepository.save(atual);
    }

    @Transactional
    public void deletar(Long id) {
        Fornecedor atual = buscarPorId(id);
        fornecedorRepository.delete(atual);
    }
}
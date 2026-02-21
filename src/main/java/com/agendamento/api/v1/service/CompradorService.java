package com.agendamento.api.v1.service;

import com.agendamento.api.v1.domain.enumeration.Status;
import com.agendamento.api.v1.exception.ResourceNotFoundException;
import com.agendamento.api.v1.domain.model.Comprador;
import com.agendamento.api.v1.domain.model.GrupoEmpresarial;
import com.agendamento.api.v1.repository.CompradorRepository;
import com.agendamento.api.v1.repository.GrupoEmpresarialRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CompradorService {

    private final CompradorRepository compradorRepository;
    private final GrupoEmpresarialRepository grupoRepository;

    @Transactional(readOnly = true)
    public GrupoEmpresarial buscarGrupo(Long grupoEmpresarialId) {
        return grupoRepository.findById(grupoEmpresarialId)
                .orElseThrow(() -> new ResourceNotFoundException("Grupo empresarial não encontrado. id=" + grupoEmpresarialId));
    }

    @Transactional(readOnly = true)
    public List<Comprador> listar(Long grupoEmpresarialId) {
        if (grupoEmpresarialId == null) return compradorRepository.findAll();
        return compradorRepository.findByGrupoEmpresarialId(grupoEmpresarialId);
    }

    @Transactional(readOnly = true)
    public Comprador buscarPorId(Long id) {
        return compradorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comprador não encontrado. id=" + id));
    }

    @Transactional
    public Comprador criar(Comprador novo) {
        if (novo.getId() == null) throw new IllegalArgumentException("O campo 'id' é obrigatório.");
        if (novo.getGrupoEmpresarial() == null || novo.getGrupoEmpresarial().getId() == null)
            throw new IllegalArgumentException("O campo 'grupoEmpresarialId' é obrigatório.");
        if (novo.getDescricao() == null || novo.getDescricao().isBlank())
            throw new IllegalArgumentException("O campo 'descricao' é obrigatório.");

        Long grupoId = novo.getGrupoEmpresarial().getId();
        buscarGrupo(grupoId);

        if (compradorRepository.findById(novo.getId()).isPresent()) {
            throw new IllegalArgumentException("Já existe comprador com este id.");
        }

        if (novo.getStatus() == null)
            novo.setStatus(
                    Status.valueOf(Status.ATIVO.getCodigo())
            );

        return compradorRepository.save(novo);
    }

    @Transactional
    public Comprador atualizar(Long id, Comprador dados) {
        Comprador atual = buscarPorId(id);

        if (dados.getGrupoEmpresarial() != null && dados.getGrupoEmpresarial().getId() != null) {
            Long novoGrupoId = dados.getGrupoEmpresarial().getId();
            Long atualGrupoId = atual.getGrupoEmpresarial().getId();
            if (!novoGrupoId.equals(atualGrupoId)) {
                throw new IllegalArgumentException("Não é permitido alterar o grupo empresarial do comprador.");
            }
        }

        if (dados.getDescricao() != null && !dados.getDescricao().isBlank()) {
            atual.setDescricao(dados.getDescricao());
        }

        return compradorRepository.save(atual);
    }

    @Transactional
    public Comprador alterarStatus(Long id, Status status) {
        Comprador atual = buscarPorId(id);
        atual.setStatus(
                Status.valueOf(status.getCodigo())
        );
        return compradorRepository.save(atual);
    }

    @Transactional
    public void deletar(Long id) {
        Comprador atual = buscarPorId(id);
        compradorRepository.delete(atual);
    }
}
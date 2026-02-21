package com.agendamento.api.v1.service;

import com.agendamento.api.v1.domain.enumeration.Status;
import com.agendamento.api.v1.exception.ResourceNotFoundException;
import com.agendamento.api.v1.domain.model.Filial;
import com.agendamento.api.v1.domain.model.GrupoEmpresarial;
import com.agendamento.api.v1.repository.FilialRepository;
import com.agendamento.api.v1.repository.GrupoEmpresarialRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FilialService {

    private final FilialRepository filialRepository;
    private final GrupoEmpresarialRepository grupoRepository;

    @Transactional(readOnly = true)
    public List<Filial> listar(Long grupoEmpresarialId) {
        if (grupoEmpresarialId == null) {
            return filialRepository.findAll();
        }
        return filialRepository.findByGrupoEmpresarialId(grupoEmpresarialId);
    }

    @Transactional(readOnly = true)
    public Filial buscarPorId(Long id) {
        return filialRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Filial não encontrada. id=" + id));
    }

    @Transactional(readOnly = true)
    public GrupoEmpresarial buscarGrupo(Long grupoEmpresarialId) {
        return grupoRepository.findById(grupoEmpresarialId)
                .orElseThrow(() -> new ResourceNotFoundException("Grupo empresarial não encontrado. id=" + grupoEmpresarialId));
    }

    @Transactional
    public Filial criar(Filial novo) {
        if (novo.getId() == null) throw new IllegalArgumentException("O campo 'id' é obrigatório.");
        if (novo.getGrupoEmpresarial() == null || novo.getGrupoEmpresarial().getId() == null)
            throw new IllegalArgumentException("O campo 'grupoEmpresarialId' é obrigatório.");
        if (novo.getDescricao() == null || novo.getDescricao().isBlank())
            throw new IllegalArgumentException("O campo 'descricao' é obrigatório.");
        if (novo.getCnpj() == null || novo.getCnpj().isBlank())
            throw new IllegalArgumentException("O campo 'cnpj' é obrigatório.");

        Long grupoId = novo.getGrupoEmpresarial().getId();
        buscarGrupo(grupoId);

        if (filialRepository.findById(novo.getId()).isPresent()) {
            throw new IllegalArgumentException("Já existe filial com este id.");
        }

        filialRepository.findByGrupoEmpresarialIdAndCnpj(grupoId, novo.getCnpj())
                .ifPresent(f -> { throw new IllegalArgumentException("Já existe filial com este CNPJ neste grupo empresarial."); });

        if (novo.getStatus() == null)
            novo.setStatus(Status.valueOf(
                    Status.ATIVO.getCodigo())
            );
        return filialRepository.save(novo);
    }

    @Transactional
    public Filial atualizar(Long id, Filial dados) {
        Filial atual = buscarPorId(id);

        if (dados.getGrupoEmpresarial() != null && dados.getGrupoEmpresarial().getId() != null) {
            Long novoGrupoId = dados.getGrupoEmpresarial().getId();
            Long atualGrupoId = atual.getGrupoEmpresarial().getId();
            if (!novoGrupoId.equals(atualGrupoId)) {
                throw new IllegalArgumentException("Não é permitido alterar o grupo empresarial da filial.");
            }
        }

        if (dados.getDescricao() != null && !dados.getDescricao().isBlank()) atual.setDescricao(dados.getDescricao());

        if (dados.getCnpj() != null && !dados.getCnpj().isBlank()) {
            String cnpjNovo = dados.getCnpj();
            String cnpjAtual = atual.getCnpj();

            if (!cnpjNovo.equals(cnpjAtual)) {
                Long grupoId = atual.getGrupoEmpresarial().getId();
                filialRepository.findByGrupoEmpresarialIdAndCnpj(grupoId, cnpjNovo)
                        .ifPresent(f -> { throw new IllegalArgumentException("Já existe filial com este CNPJ neste grupo empresarial."); });
                atual.setCnpj(cnpjNovo);
            }
        }

        if (dados.getEndereco() != null) atual.setEndereco(dados.getEndereco());
        if (dados.getBairro() != null) atual.setBairro(dados.getBairro());
        if (dados.getCodigoIbgeCidade() != null) atual.setCodigoIbgeCidade(dados.getCodigoIbgeCidade());
        if (dados.getUf() != null) atual.setUf(dados.getUf());
        if (dados.getCep() != null) atual.setCep(dados.getCep());
        if (dados.getCd() != null) atual.setCd(dados.getCd());
        if (dados.getWms() != null) atual.setWms(dados.getWms());
        if (dados.getFlagRegional() != null) atual.setFlagRegional(dados.getFlagRegional());
        if (dados.getDescricaoRegional() != null) atual.setDescricaoRegional(dados.getDescricaoRegional());

        return filialRepository.save(atual);
    }

    @Transactional
    public Filial alterarStatus(Long id, Status status) {
        Filial atual = buscarPorId(id);
        atual.setStatus(Status.valueOf(status.getCodigo()));
        return filialRepository.save(atual);
    }

    @Transactional
    public void deletar(Long id) {
        Filial atual = buscarPorId(id);
        filialRepository.delete(atual);
    }
}
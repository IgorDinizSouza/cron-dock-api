package com.agendamento.api.v1.service;

import com.agendamento.api.v1.domain.dto.request.AutonomiaRequest;
import com.agendamento.api.v1.exception.ResourceNotFoundException;
import com.agendamento.api.v1.domain.model.AutonomiaProduto;
import com.agendamento.api.v1.domain.model.Filial;
import com.agendamento.api.v1.domain.model.GrupoEmpresarial;
import com.agendamento.api.v1.domain.model.Produto;
import com.agendamento.api.v1.repository.AutonomiaProdutoRepository;
import com.agendamento.api.v1.repository.FilialRepository;
import com.agendamento.api.v1.repository.GrupoEmpresarialRepository;
import com.agendamento.api.v1.repository.ProdutoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AutonomiaService {

    private final AutonomiaProdutoRepository repository;
    private final GrupoEmpresarialRepository grupoRepository;
    private final FilialRepository filialRepository;
    private final ProdutoRepository produtoRepository;

    @Transactional(readOnly = true)
    public List<AutonomiaProduto> listar(Long grupoId, Long filialId) {
        if (filialId != null) return repository.findByGrupoEmpresarialIdAndFilialId(grupoId, filialId);
        return repository.findByGrupoEmpresarialId(grupoId);
    }

    @Transactional(readOnly = true)
    public AutonomiaProduto buscarPorId(Long grupoId, Long id) {
        AutonomiaProduto a = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Autonomia não encontrada. id=" + id));
        if (!a.getGrupoEmpresarial().getId().equals(grupoId)) {
            throw new ResourceNotFoundException("Autonomia não encontrada para o grupo informado. id=" + id);
        }
        return a;
    }

    private GrupoEmpresarial requireGrupo(Long grupoId) {
        return grupoRepository.findById(grupoId)
                .orElseThrow(() -> new ResourceNotFoundException("Grupo empresarial não encontrado. id=" + grupoId));
    }

    private Filial requireFilialDoGrupo(Long grupoId, Long filialId) {
        Filial f = filialRepository.findById(filialId)
                .orElseThrow(() -> new ResourceNotFoundException("Filial não encontrada. id=" + filialId));
        if (!f.getGrupoEmpresarial().getId().equals(grupoId)) {
            throw new IllegalArgumentException("Filial não pertence ao grupo empresarial informado.");
        }
        return f;
    }

    private Produto requireProdutoDoGrupo(Long grupoId, Long produtoId) {
        Produto p = produtoRepository.findById(produtoId)
                .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado. id=" + produtoId));
        if (!p.getGrupoEmpresarial().getId().equals(grupoId)) {
            throw new IllegalArgumentException("Produto não pertence ao grupo empresarial informado.");
        }
        return p;
    }

    @Transactional
    public AutonomiaProduto criar(AutonomiaRequest req) {
        Long grupoId = req.grupoEmpresarialId();
        requireGrupo(grupoId);

        repository.findByGrupoEmpresarialIdAndFilialIdAndProdutoId(grupoId, req.idFilial(), req.idProduto())
                .ifPresent(x -> { throw new IllegalArgumentException("Já existe autonomia cadastrada para esta filial e produto."); });

        Filial filial = requireFilialDoGrupo(grupoId, req.idFilial());
        Produto produto = requireProdutoDoGrupo(grupoId, req.idProduto());

        AutonomiaProduto novo = AutonomiaProduto.builder()
                .grupoEmpresarial(filial.getGrupoEmpresarial())
                .filial(filial)
                .produto(produto)
                .autonomia(req.autonomia())
                .build();

        return repository.save(novo);
    }

    @Transactional
    public AutonomiaProduto atualizar(Long grupoId, Long id, Integer autonomia) {
        AutonomiaProduto atual = buscarPorId(grupoId, id);
        if (autonomia == null || autonomia < 0) throw new IllegalArgumentException("autonomia deve ser maior ou igual a 0.");
        atual.setAutonomia(autonomia);
        return repository.save(atual);
    }

    @Transactional
    public void deletar(Long grupoId, Long id) {
        AutonomiaProduto atual = buscarPorId(grupoId, id);
        repository.delete(atual);
    }
}

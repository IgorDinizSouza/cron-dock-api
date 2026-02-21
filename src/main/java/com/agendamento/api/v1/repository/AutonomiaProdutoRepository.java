package com.agendamento.api.v1.repository;

import com.agendamento.api.v1.domain.model.AutonomiaProduto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AutonomiaProdutoRepository extends JpaRepository<AutonomiaProduto, Long> {

    Optional<AutonomiaProduto> findByGrupoEmpresarialIdAndFilialIdAndProdutoId(Long grupoId, Long filialId, Long produtoId);

    List<AutonomiaProduto> findByGrupoEmpresarialId(Long grupoId);
    List<AutonomiaProduto> findByGrupoEmpresarialIdAndFilialId(Long grupoId, Long filialId);
}

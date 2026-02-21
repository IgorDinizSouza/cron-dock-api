package com.agendamento.api.v1.repository;

import com.agendamento.api.v1.domain.model.Produto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    List<Produto> findByGrupoEmpresarialId(Long grupoEmpresarialId);

    Optional<Produto> findByGrupoEmpresarialIdAndId(Long grupoEmpresarialId, Long id);
}
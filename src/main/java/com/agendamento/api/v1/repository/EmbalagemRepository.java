package com.agendamento.api.v1.repository;

import com.agendamento.api.v1.domain.model.Embalagem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmbalagemRepository extends JpaRepository<Embalagem, Long> {
    List<Embalagem> findByGrupoEmpresarialId(Long grupoEmpresarialId);
    List<Embalagem> findByProdutoId(Long produtoId);
}
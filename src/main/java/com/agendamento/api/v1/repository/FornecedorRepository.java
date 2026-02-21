package com.agendamento.api.v1.repository;

import com.agendamento.api.v1.domain.model.Fornecedor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FornecedorRepository extends JpaRepository<Fornecedor, Long> {

    List<Fornecedor> findByGrupoEmpresarialId(Long grupoEmpresarialId);

    Optional<Fornecedor> findByGrupoEmpresarialIdAndCnpj(Long grupoEmpresarialId, String cnpj);
}
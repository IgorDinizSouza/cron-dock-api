package com.agendamento.api.v1.repository;

import com.agendamento.api.v1.domain.model.Filial;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FilialRepository extends JpaRepository<Filial, Long> {

    List<Filial> findByGrupoEmpresarialId(Long grupoEmpresarialId);

    Optional<Filial> findByGrupoEmpresarialIdAndCnpj(Long grupoEmpresarialId, String cnpj);
}
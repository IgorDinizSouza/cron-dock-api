package com.agendamento.api.v1.repository;

import com.agendamento.api.v1.domain.model.Comprador;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CompradorRepository extends JpaRepository<Comprador, Long> {

    List<Comprador> findByGrupoEmpresarialId(Long grupoEmpresarialId);
    Optional<Comprador> findByGrupoEmpresarialIdAndId(Long grupoEmpresarialId, Long id);
}
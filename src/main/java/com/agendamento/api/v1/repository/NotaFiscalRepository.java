package com.agendamento.api.v1.repository;

import com.agendamento.api.v1.domain.model.NotaFiscal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NotaFiscalRepository extends JpaRepository<NotaFiscal, Long> {
    List<NotaFiscal> findByGrupoEmpresarialId(Long grupoEmpresarialId);
    List<NotaFiscal> findByFilialId(Long filialId);

    Optional<NotaFiscal> findByGrupoEmpresarialIdAndFilialIdAndNotaFiscalFornecedor(Long grupoEmpresarialId, Long filialId, Long notaFiscalFornecedor);
}
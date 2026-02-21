package com.agendamento.api.v1.repository;

import com.agendamento.api.v1.domain.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    List<Pedido> findByGrupoEmpresarialId(Long grupoEmpresarialId);

    List<Pedido> findByFilialId(Long filialId);

    Optional<Pedido> findByGrupoEmpresarialIdAndFilialIdAndIdPedido(Long grupoEmpresarialId, Long filialId, Long idPedido);
}

package com.agendamento.api.v1.domain.model;

import com.agendamento.api.v1.domain.enumeration.Status;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "grupo_empresarial")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GrupoEmpresarial {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "descricao", length = 100, nullable = false)
    private String descricao;

    @Column(name = "cnpj", length = 50, nullable = false, unique = true)
    private String cnpj;

    @Column(name = "status", nullable = false)
    private Status status;

    @Column(name = "data_criacao", nullable = false, updatable = false)
    private LocalDateTime dataCriacao;

    @PrePersist
    protected void onCreate() {
        this.dataCriacao = LocalDateTime.now();
    }
}
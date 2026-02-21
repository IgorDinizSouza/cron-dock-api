package com.agendamento.api.v1.controller;

import com.agendamento.api.v1.domain.dto.request.FornecedorRequest;
import com.agendamento.api.v1.domain.dto.response.FornecedorResponse;
import com.agendamento.api.v1.domain.enumeration.Status;
import com.agendamento.api.v1.domain.mapper.FornecedorMapper;
import com.agendamento.api.v1.domain.model.Fornecedor;
import com.agendamento.api.v1.domain.model.GrupoEmpresarial;
import com.agendamento.api.v1.service.FornecedorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/fornecedor")
@RequiredArgsConstructor
public class FornecedorController {

    private final FornecedorService service;

    @GetMapping
    public ResponseEntity<List<FornecedorResponse>> listar(@RequestParam(required = false) Long grupoEmpresarialId) {
        List<FornecedorResponse> resp = service.listar(grupoEmpresarialId).stream()
                .map(FornecedorMapper::toResponse)
                .toList();
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FornecedorResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(FornecedorMapper.toResponse(service.buscarPorId(id)));
    }

    @PostMapping
    public ResponseEntity<FornecedorResponse> criar(@Valid @RequestBody FornecedorRequest req) {
        GrupoEmpresarial grupo = service.buscarGrupo(req.grupoEmpresarialId());
        Fornecedor entity = FornecedorMapper.toEntity(req, grupo);

        Fornecedor salvo = service.criar(entity);
        return ResponseEntity
                .created(URI.create("/api/v1/fornecedor/" + salvo.getId()))
                .body(FornecedorMapper.toResponse(salvo));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FornecedorResponse> atualizar(@PathVariable Long id, @Valid @RequestBody FornecedorRequest req) {
        Fornecedor dados;
        if (req.grupoEmpresarialId() != null) {
            GrupoEmpresarial grupo = service.buscarGrupo(req.grupoEmpresarialId());
            dados = FornecedorMapper.toEntity(req, grupo);
        } else {
            dados = Fornecedor.builder()
                    .cnpj(req.cnpj())
                    .razaoSocial(req.razaoSocial())
                    .cidade(req.cidade())
                    .uf(req.uf())
                    .dataCadastro(req.dataCadastro())
                    .build();
        }

        Fornecedor atualizado = service.atualizar(id, dados);
        return ResponseEntity.ok(FornecedorMapper.toResponse(atualizado));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<FornecedorResponse> alterarStatus(@PathVariable Long id, @RequestParam Status status) {
        Fornecedor atualizado = service.alterarStatus(id, status);
        return ResponseEntity.ok(FornecedorMapper.toResponse(atualizado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
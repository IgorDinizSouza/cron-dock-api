package com.agendamento.api.v1.controller;

import com.agendamento.api.v1.domain.dto.request.CompradorRequest;
import com.agendamento.api.v1.domain.dto.response.CompradorResponse;
import com.agendamento.api.v1.domain.enumeration.Status;
import com.agendamento.api.v1.domain.mapper.CompradorMapper;
import com.agendamento.api.v1.domain.model.Comprador;
import com.agendamento.api.v1.domain.model.GrupoEmpresarial;
import com.agendamento.api.v1.service.CompradorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/comprador")
@RequiredArgsConstructor
public class CompradorController {

    private final CompradorService service;

    @GetMapping
    public ResponseEntity<List<CompradorResponse>> listar(@RequestParam(required = false) Long grupoEmpresarialId) {
        List<CompradorResponse> resp = service.listar(grupoEmpresarialId).stream()
                .map(CompradorMapper::toResponse)
                .toList();
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CompradorResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(CompradorMapper.toResponse(service.buscarPorId(id)));
    }

    @PostMapping
    public ResponseEntity<CompradorResponse> criar(@Valid @RequestBody CompradorRequest req) {
        GrupoEmpresarial grupo = service.buscarGrupo(req.grupoEmpresarialId());
        Comprador entity = CompradorMapper.toEntity(req, grupo);

        Comprador salvo = service.criar(entity);
        return ResponseEntity
                .created(URI.create("/api/v1/comprador/" + salvo.getId()))
                .body(CompradorMapper.toResponse(salvo));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CompradorResponse> atualizar(@PathVariable Long id, @Valid @RequestBody CompradorRequest req) {
        Comprador dados = Comprador.builder()
                .descricao(req.descricao())
                .build();

        Comprador atualizado = service.atualizar(id, dados);
        return ResponseEntity.ok(CompradorMapper.toResponse(atualizado));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<CompradorResponse> alterarStatus(@PathVariable Long id, @RequestParam Status status) {
        Comprador atualizado = service.alterarStatus(id, status);
        return ResponseEntity.ok(CompradorMapper.toResponse(atualizado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
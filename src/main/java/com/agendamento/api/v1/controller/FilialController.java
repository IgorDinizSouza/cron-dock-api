package com.agendamento.api.v1.controller;

import com.agendamento.api.v1.domain.dto.request.FilialRequest;
import com.agendamento.api.v1.domain.dto.response.FilialResponse;
import com.agendamento.api.v1.domain.enumeration.Status;
import com.agendamento.api.v1.domain.mapper.FilialMapper;
import com.agendamento.api.v1.domain.model.Filial;
import com.agendamento.api.v1.domain.model.GrupoEmpresarial;
import com.agendamento.api.v1.service.FilialService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/filial")
@RequiredArgsConstructor
public class FilialController {

    private final FilialService service;

    @GetMapping
    public ResponseEntity<List<FilialResponse>> listar(@RequestParam(required = false) Long grupoEmpresarialId) {
        List<FilialResponse> resp = service.listar(grupoEmpresarialId).stream()
                .map(FilialMapper::toResponse)
                .toList();
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FilialResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(FilialMapper.toResponse(service.buscarPorId(id)));
    }

    @PostMapping
    public ResponseEntity<FilialResponse> criar(@Valid @RequestBody FilialRequest req) {
        GrupoEmpresarial grupo = service.buscarGrupo(req.grupoEmpresarialId());
        Filial entity = FilialMapper.toEntity(req, grupo);

        Filial salvo = service.criar(entity);
        return ResponseEntity
                .created(URI.create("/api/v1/filial/" + salvo.getId()))
                .body(FilialMapper.toResponse(salvo));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FilialResponse> atualizar(@PathVariable Long id, @Valid @RequestBody FilialRequest req) {
        Filial dados;
        if (req.grupoEmpresarialId() != null) {
            GrupoEmpresarial grupo = service.buscarGrupo(req.grupoEmpresarialId());
            dados = FilialMapper.toEntity(req, grupo);
        } else {
            dados = FilialMapper.toEntity(req, GrupoEmpresarial.builder().id(null).build());
        }

        Filial atualizado = service.atualizar(id, dados);
        return ResponseEntity.ok(FilialMapper.toResponse(atualizado));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<FilialResponse> alterarStatus(@PathVariable Long id, @RequestParam Status status) {
        Filial atualizado = service.alterarStatus(id, status);
        return ResponseEntity.ok(FilialMapper.toResponse(atualizado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}

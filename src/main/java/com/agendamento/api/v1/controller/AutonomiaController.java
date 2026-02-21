package com.agendamento.api.v1.controller;

import com.agendamento.api.v1.domain.dto.request.AutonomiaRequest;
import com.agendamento.api.v1.domain.dto.response.AutonomiaResponse;
import com.agendamento.api.v1.domain.mapper.AutonomiaMapper;
import com.agendamento.api.v1.domain.model.AutonomiaProduto;
import com.agendamento.api.v1.service.AutonomiaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/autonomia/{grupoEmpresarialId}")
@RequiredArgsConstructor
public class AutonomiaController {

    private final AutonomiaService service;

    @GetMapping
    public ResponseEntity<List<AutonomiaResponse>> listar(
            @PathVariable Long grupoEmpresarialId,
            @RequestParam(required = false) Long filialId
    ) {
        List<AutonomiaResponse> resp = service.listar(grupoEmpresarialId, filialId).stream()
                .map(AutonomiaMapper::toResponse)
                .toList();
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AutonomiaResponse> buscarPorId(
            @PathVariable Long grupoEmpresarialId,
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(AutonomiaMapper.toResponse(service.buscarPorId(grupoEmpresarialId, id)));
    }

    @PostMapping
    public ResponseEntity<AutonomiaResponse> criar(
            @PathVariable Long grupoEmpresarialId,
            @Valid @RequestBody AutonomiaRequest req
    ) {
        if (!grupoEmpresarialId.equals(req.grupoEmpresarialId())) {
            throw new IllegalArgumentException("grupoEmpresarialId do path difere do body.");
        }

        AutonomiaProduto salvo = service.criar(req);
        return ResponseEntity
                .created(URI.create("/api/v1/autonomia/" + grupoEmpresarialId + "/" + salvo.getId()))
                .body(AutonomiaMapper.toResponse(salvo));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AutonomiaResponse> atualizar(
            @PathVariable Long grupoEmpresarialId,
            @PathVariable Long id,
            @RequestParam Integer autonomia
    ) {
        AutonomiaProduto atualizado = service.atualizar(grupoEmpresarialId, id, autonomia);
        return ResponseEntity.ok(AutonomiaMapper.toResponse(atualizado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(
            @PathVariable Long grupoEmpresarialId,
            @PathVariable Long id
    ) {
        service.deletar(grupoEmpresarialId, id);
        return ResponseEntity.noContent().build();
    }
}

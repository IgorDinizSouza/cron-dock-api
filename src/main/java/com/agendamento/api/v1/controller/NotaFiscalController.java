package com.agendamento.api.v1.controller;

import com.agendamento.api.v1.domain.dto.request.NotaFiscalRequest;
import com.agendamento.api.v1.domain.dto.response.NotaFiscalResponse;
import com.agendamento.api.v1.domain.enumeration.Status;
import com.agendamento.api.v1.domain.mapper.NotaFiscalMapper;
import com.agendamento.api.v1.domain.model.NotaFiscal;
import com.agendamento.api.v1.service.NotaFiscalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/nota-fiscal")
@RequiredArgsConstructor
public class NotaFiscalController {

    private final NotaFiscalService service;

    @GetMapping
    public ResponseEntity<List<NotaFiscalResponse>> listar(
            @RequestParam(required = false) Long grupoEmpresarialId,
            @RequestParam(required = false) Long filialId
    ) {
        List<NotaFiscalResponse> resp = service.listar(grupoEmpresarialId, filialId).stream()
                .map(NotaFiscalMapper::toResponse)
                .toList();
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/{id}")
    public ResponseEntity<NotaFiscalResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(NotaFiscalMapper.toResponse(service.buscarPorId(id)));
    }

    @PostMapping
    public ResponseEntity<NotaFiscalResponse> criar(@Valid @RequestBody NotaFiscalRequest req) {
        NotaFiscal salvo = service.criar(req);
        return ResponseEntity
                .created(URI.create("/api/v1/nota-fiscal/" + salvo.getId()))
                .body(NotaFiscalMapper.toResponse(salvo));
    }

    @PutMapping("/{id}")
    public ResponseEntity<NotaFiscalResponse> atualizar(@PathVariable Long id,@Valid @RequestBody NotaFiscalRequest req) {
        NotaFiscal atualizado = service.atualizar(id, req);
        return ResponseEntity.ok(NotaFiscalMapper.toResponse(atualizado));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<NotaFiscalResponse> alterarStatus(@PathVariable Long id, @RequestParam Status status) {
        NotaFiscal atualizado = service.alterarStatus(id, status);
        return ResponseEntity.ok(NotaFiscalMapper.toResponse(atualizado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
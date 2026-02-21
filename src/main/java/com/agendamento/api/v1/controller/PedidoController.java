package com.agendamento.api.v1.controller;

import com.agendamento.api.v1.domain.dto.request.PedidoRequest;
import com.agendamento.api.v1.domain.dto.response.PedidoResponse;
import com.agendamento.api.v1.domain.mapper.PedidoMapper;
import com.agendamento.api.v1.domain.model.Pedido;
import com.agendamento.api.v1.service.PedidoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/pedido")
@RequiredArgsConstructor
public class PedidoController {

    private final PedidoService service;

    @GetMapping
    public ResponseEntity<List<PedidoResponse>> listar(
            @RequestParam(required = false) Long grupoEmpresarialId,
            @RequestParam(required = false) Long filialId
    ) {
        List<PedidoResponse> resp = service.listar(grupoEmpresarialId, filialId).stream()
                .map(PedidoMapper::toResponse)
                .toList();
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PedidoResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(PedidoMapper.toResponse(service.buscarPorId(id)));
    }

    @PostMapping
    public ResponseEntity<PedidoResponse> criar(@Valid @RequestBody PedidoRequest req) {
        Pedido salvo = service.criar(req);
        return ResponseEntity
                .created(URI.create("/api/v1/pedido/" + salvo.getId()))
                .body(PedidoMapper.toResponse(salvo));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PedidoResponse> atualizar(@PathVariable Long id,@Valid @RequestBody PedidoRequest req) {
        Pedido atualizado = service.atualizar(id, req);
        return ResponseEntity.ok(PedidoMapper.toResponse(atualizado));
    }

    @PutMapping("/grupos/{grupoEmpresarialId}/pedido/{id}/status-pedido")
    public ResponseEntity<PedidoResponse> alterarStatusPedido(
            @PathVariable Long grupoEmpresarialId,
            @PathVariable Long id,
            @RequestParam Integer statusPedido
    ) {
        Pedido atualizado = service.alterarStatusPedido(grupoEmpresarialId, id, statusPedido);
        return ResponseEntity.ok(PedidoMapper.toResponse(atualizado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}

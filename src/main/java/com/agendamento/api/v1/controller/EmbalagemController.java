package com.agendamento.api.v1.controller;

import com.agendamento.api.v1.domain.dto.request.EmbalagemRequest;
import com.agendamento.api.v1.domain.dto.response.EmbalagemResponse;
import com.agendamento.api.v1.domain.enumeration.Status;
import com.agendamento.api.v1.domain.mapper.EmbalagemMapper;
import com.agendamento.api.v1.domain.model.Embalagem;
import com.agendamento.api.v1.domain.model.GrupoEmpresarial;
import com.agendamento.api.v1.domain.model.Produto;
import com.agendamento.api.v1.service.EmbalagemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/embalagem")
@RequiredArgsConstructor
public class EmbalagemController {

    private final EmbalagemService service;

    @GetMapping
    public ResponseEntity<List<EmbalagemResponse>> listar(
            @RequestParam(required = false) Long grupoEmpresarialId,
            @RequestParam(required = false) Long produtoId
    ) {
        List<EmbalagemResponse> resp = service.listar(grupoEmpresarialId, produtoId).stream()
                .map(EmbalagemMapper::toResponse)
                .toList();
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmbalagemResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(EmbalagemMapper.toResponse(service.buscarPorId(id)));
    }

    @PostMapping
    public ResponseEntity<EmbalagemResponse> criar(@Valid @RequestBody EmbalagemRequest req) {
        GrupoEmpresarial grupo = service.buscarGrupo(req.grupoEmpresarialId());
        Produto produto = service.buscarProdutoDoGrupo(req.grupoEmpresarialId(), req.idProduto());

        Embalagem entity = EmbalagemMapper.toEntity(req, grupo, produto);
        Embalagem salvo = service.criar(entity);

        return ResponseEntity
                .created(URI.create("/api/v1/embalagem/" + salvo.getId()))
                .body(EmbalagemMapper.toResponse(salvo));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EmbalagemResponse> atualizar(@PathVariable Long id, @Valid @RequestBody EmbalagemRequest req) {

        Produto produto = (req.idProduto() != null)
                ? Produto.builder().id(req.idProduto()).build()
                : null;

        Embalagem dados = Embalagem.builder()
                .grupoEmpresarial(req.grupoEmpresarialId() != null ? GrupoEmpresarial.builder().id(req.grupoEmpresarialId()).build() : null)
                .produto(produto)
                .digito(req.digito())
                .codigoBarra(req.codigoBarra())
                .sigla(req.sigla())
                .multiplicador1(req.multiplicador1())
                .multiplicador2(req.multiplicador2())
                .build();

        Embalagem atualizado = service.atualizar(id, dados);
        return ResponseEntity.ok(EmbalagemMapper.toResponse(atualizado));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<EmbalagemResponse> alterarStatus(@PathVariable Long id, @RequestParam Status status) {
        Embalagem atualizado = service.alterarStatus(id, status);
        return ResponseEntity.ok(EmbalagemMapper.toResponse(atualizado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
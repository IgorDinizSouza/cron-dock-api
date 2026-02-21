package com.agendamento.api.v1.controller;

import com.agendamento.api.v1.domain.dto.request.ProdutoRequest;
import com.agendamento.api.v1.domain.dto.response.ProdutoResponse;
import com.agendamento.api.v1.domain.enumeration.Status;
import com.agendamento.api.v1.domain.mapper.ProdutoMapper;
import com.agendamento.api.v1.domain.model.Comprador;
import com.agendamento.api.v1.domain.model.GrupoEmpresarial;
import com.agendamento.api.v1.domain.model.Produto;
import com.agendamento.api.v1.service.ProdutoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/produto")
@RequiredArgsConstructor
public class ProdutoController {

    private final ProdutoService service;

    @GetMapping
    public ResponseEntity<List<ProdutoResponse>> listar(@RequestParam(required = false) Long grupoEmpresarialId) {
        List<ProdutoResponse> resp = service.listar(grupoEmpresarialId).stream()
                .map(ProdutoMapper::toResponse)
                .toList();
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProdutoResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(ProdutoMapper.toResponse(service.buscarPorId(id)));
    }

    @PostMapping
    public ResponseEntity<ProdutoResponse> criar( @Valid @RequestBody ProdutoRequest req) {
        GrupoEmpresarial grupo = service.buscarGrupo(req.grupoEmpresarialId());

        Comprador comprador = null;
        if (req.comprador() != null) {
            comprador = service.buscarCompradorDoGrupo(req.grupoEmpresarialId(), req.comprador());
        }

        Produto entity = ProdutoMapper.toEntity(req, grupo, comprador);
        Produto salvo = service.criar(entity);

        return ResponseEntity
                .created(URI.create("/api/v1/produto/" + salvo.getId()))
                .body(ProdutoMapper.toResponse(salvo));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProdutoResponse> atualizar(@PathVariable Long id,  @Valid @RequestBody ProdutoRequest req) {
        GrupoEmpresarial grupo = (req.grupoEmpresarialId() != null) ? service.buscarGrupo(req.grupoEmpresarialId()) : null;

        Comprador comprador = null;
        if (req.comprador() != null) {
            comprador = service.buscarCompradorDoGrupo(req.grupoEmpresarialId(), req.comprador());
        }

        Produto dados = Produto.builder()
                .grupoEmpresarial(grupo)
                .comprador(comprador)
                .descricao(req.descricao())
                .complemento(req.complemento())
                .lastro(req.lastro())
                .altura(req.altura())
                .peso(req.peso())
                .pesoLiquido(req.pesoLiquido())
                .composicao(req.composicao())
                .dataCadastro(req.dataCadastro())
                .build();

        Produto atualizado = service.atualizar(id, dados);
        return ResponseEntity.ok(ProdutoMapper.toResponse(atualizado));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ProdutoResponse> alterarStatus(@PathVariable Long id, @RequestParam Status status) {
        Produto atualizado = service.alterarStatus(id, status);
        return ResponseEntity.ok(ProdutoMapper.toResponse(atualizado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
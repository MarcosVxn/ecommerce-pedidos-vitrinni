package com.ecommerce.pedidos.vitrinni.controller;

import com.ecommerce.pedidos.vitrinni.dto.request.ProdutoRequest;
import com.ecommerce.pedidos.vitrinni.dto.response.ProdutoResponse;
import com.ecommerce.pedidos.vitrinni.exceptions.ProdutoNaoEncontrado;
import com.ecommerce.pedidos.vitrinni.model.Product.Produto;
import com.ecommerce.pedidos.vitrinni.service.ProdutoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/produtos")
public class ProdutoController {
    private final ProdutoService service;

    public ProdutoController(ProdutoService service) {
        this.service = service;
    }

    @GetMapping
    public List<ProdutoResponse> listar(@RequestParam(required = false) String nome) {
        List<Produto> produtos = nome == null || nome.isBlank()
                ? service.listarTodos()
                : service.buscarPorNome(nome);
        return produtos.stream().map(ProdutoResponse::from).toList();
    }

    @GetMapping("/{id}")
    public ProdutoResponse buscar(@PathVariable Long id) throws ProdutoNaoEncontrado {
        return ProdutoResponse.from(service.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<ProdutoResponse> criar(@Valid @RequestBody ProdutoRequest request) {
        Produto salvo = service.salvar(request.toDomain());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(salvo.getId()).toUri();
        return ResponseEntity.created(location).body(ProdutoResponse.from(salvo));
    }

    @PutMapping("/{id}")
    public ProdutoResponse atualizar(@PathVariable Long id, @Valid @RequestBody ProdutoRequest request)
            throws ProdutoNaoEncontrado {
        return ProdutoResponse.from(service.atualizar(id, request.toDomain()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) throws ProdutoNaoEncontrado {
        service.inativar(id);
        return ResponseEntity.noContent().build();
    }
}

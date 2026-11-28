package com.ecommerce.pedidos.vitrinni.controller;

import com.ecommerce.pedidos.vitrinni.dto.request.ClientePatchRequest;
import com.ecommerce.pedidos.vitrinni.dto.request.ClienteRequest;
import com.ecommerce.pedidos.vitrinni.dto.response.ClienteResponse;
import com.ecommerce.pedidos.vitrinni.exceptions.ClienteNaoEncontradoException;
import com.ecommerce.pedidos.vitrinni.model.Client.Cliente;
import com.ecommerce.pedidos.vitrinni.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/clientes")
public class ClienteController {
    private final ClienteService service;

    public ClienteController(ClienteService service) {
        this.service = service;
    }

    @GetMapping
    public List<ClienteResponse> listar() {
        return service.listarTodos().stream().map(ClienteResponse::from).toList();
    }

    @GetMapping("/{id}")
    public ClienteResponse buscar(@PathVariable Long id) throws ClienteNaoEncontradoException {
        return ClienteResponse.from(service.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<ClienteResponse> criar(@Valid @RequestBody ClienteRequest request) {
        Cliente salvo = service.salvar(request.toDomain());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(salvo.getId()).toUri();
        return ResponseEntity.created(location).body(ClienteResponse.from(salvo));
    }

    @PutMapping("/{id}")
    public ClienteResponse atualizar(@PathVariable Long id, @Valid @RequestBody ClienteRequest request)
            throws ClienteNaoEncontradoException {
        return ClienteResponse.from(service.atualizar(id, request.toDomain()));
    }

    @PatchMapping("/{id}")
    public ClienteResponse atualizarParcial(@PathVariable Long id,
                                            @Valid @RequestBody ClientePatchRequest request)
            throws ClienteNaoEncontradoException {
        return ClienteResponse.from(service.atualizarEmail(id, request.email()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) throws ClienteNaoEncontradoException {
        service.remover(id);
        return ResponseEntity.noContent().build();
    }
}

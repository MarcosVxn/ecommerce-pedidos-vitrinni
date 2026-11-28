package com.ecommerce.pedidos.vitrinni.controller;

import com.ecommerce.pedidos.vitrinni.dto.request.ItemPedidoRequest;
import com.ecommerce.pedidos.vitrinni.dto.request.PagamentoRequest;
import com.ecommerce.pedidos.vitrinni.dto.request.PedidoRequest;
import com.ecommerce.pedidos.vitrinni.dto.response.PedidoResponse;
import com.ecommerce.pedidos.vitrinni.exceptions.ClienteNaoEncontradoException;
import com.ecommerce.pedidos.vitrinni.exceptions.EstoqueInsuficienteException;
import com.ecommerce.pedidos.vitrinni.exceptions.PagamentoRecusadoException;
import com.ecommerce.pedidos.vitrinni.exceptions.PedidoInvalidoException;
import com.ecommerce.pedidos.vitrinni.exceptions.PedidoNaoEncontradoException;
import com.ecommerce.pedidos.vitrinni.exceptions.ProdutoNaoEncontrado;
import com.ecommerce.pedidos.vitrinni.model.Order.Pedido;
import com.ecommerce.pedidos.vitrinni.model.Order.SituacaoPedido;
import com.ecommerce.pedidos.vitrinni.service.ClienteService;
import com.ecommerce.pedidos.vitrinni.service.PedidoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
public class PedidoController {
    private final PedidoService service;
    private final ClienteService clienteService;

    public PedidoController(PedidoService service, ClienteService clienteService) {
        this.service = service;
        this.clienteService = clienteService;
    }

    @GetMapping("/pedidos")
    public List<PedidoResponse> listar(@RequestParam(required = false) Long clienteId,
                                       @RequestParam(required = false) SituacaoPedido situacao) {
        List<Pedido> pedidos = clienteId != null
                ? service.listarPorCliente(clienteId)
                : situacao != null ? service.listarPorSituacao(situacao) : service.listarTodos();
        return pedidos.stream().map(PedidoResponse::from).toList();
    }

    @GetMapping("/pedidos/{id}")
    public PedidoResponse buscar(@PathVariable Long id) throws PedidoNaoEncontradoException {
        return PedidoResponse.from(service.buscarPorId(id));
    }

    @GetMapping("/clientes/{clienteId}/pedidos")
    public List<PedidoResponse> listarPorCliente(@PathVariable Long clienteId) {
        return service.listarPorCliente(clienteId).stream().map(PedidoResponse::from).toList();
    }

    @PostMapping("/pedidos")
    public ResponseEntity<PedidoResponse> criar(@Valid @RequestBody PedidoRequest request)
            throws ClienteNaoEncontradoException {
        Pedido salvo = service.salvar(request.toDomain(clienteService.buscarPorId(request.clienteId())));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(salvo.getId()).toUri();
        return ResponseEntity.created(location).body(PedidoResponse.from(salvo));
    }

    @PostMapping("/pedidos/{id}/itens")
    public ResponseEntity<PedidoResponse> adicionarItem(@PathVariable Long id,
                                                        @Valid @RequestBody ItemPedidoRequest request)
            throws PedidoNaoEncontradoException, ProdutoNaoEncontrado,
            PedidoInvalidoException, EstoqueInsuficienteException {
        return ResponseEntity.status(201).body(PedidoResponse.from(
                service.adicionarItem(id, request.produtoId(), request.quantidade())));
    }

    @PostMapping("/pedidos/{id}/pagamento")
    public PedidoResponse pagar(@PathVariable Long id, @Valid @RequestBody PagamentoRequest request)
            throws PedidoNaoEncontradoException, PedidoInvalidoException, PagamentoRecusadoException {
        return PedidoResponse.from(service.finalizarPagamento(id, request.toDomain()));
    }

    @PostMapping("/pedidos/{id}/cancelamento")
    public PedidoResponse cancelar(@PathVariable Long id)
            throws PedidoNaoEncontradoException, PedidoInvalidoException {
        return PedidoResponse.from(service.cancelar(id));
    }
}

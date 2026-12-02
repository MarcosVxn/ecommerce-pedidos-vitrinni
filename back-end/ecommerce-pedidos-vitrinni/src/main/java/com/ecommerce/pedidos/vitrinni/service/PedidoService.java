package com.ecommerce.pedidos.vitrinni.service;

import com.ecommerce.pedidos.vitrinni.exceptions.PagamentoRecusadoException;
import com.ecommerce.pedidos.vitrinni.exceptions.EstoqueInsuficienteException;
import com.ecommerce.pedidos.vitrinni.exceptions.PedidoNaoEncontradoException;
import com.ecommerce.pedidos.vitrinni.exceptions.PedidoInvalidoException;
import com.ecommerce.pedidos.vitrinni.exceptions.ProdutoNaoEncontrado;
import com.ecommerce.pedidos.vitrinni.model.Order.Pedido;
import com.ecommerce.pedidos.vitrinni.model.Order.SituacaoPedido;
import com.ecommerce.pedidos.vitrinni.model.Payment.AutorizadorPagamento;
import com.ecommerce.pedidos.vitrinni.model.Payment.FormaPagamento;
import com.ecommerce.pedidos.vitrinni.repository.PedidoRepository;
import com.ecommerce.pedidos.vitrinni.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PedidoService {
    private final PedidoRepository repository;
    private final ProdutoRepository produtoRepository;

    public PedidoService(PedidoRepository repository, ProdutoRepository produtoRepository) {
        this.repository = repository;
        this.produtoRepository = produtoRepository;
    }

    @Transactional
    public Pedido salvar(Pedido pedido) {
        if (pedido == null) {
            throw new IllegalArgumentException("Pedido não informado.");
        }
        return repository.save(pedido);
    }

    @Transactional(readOnly = true)
    public Pedido buscarPorId(Long id) throws PedidoNaoEncontradoException {
        validarId(id);
        return repository.findById(id)
                .orElseThrow(() -> new PedidoNaoEncontradoException(String.valueOf(id)));
    }

    @Transactional(readOnly = true)
    public List<Pedido> listarTodos() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Pedido> listarPorCliente(Long clienteId) {
        validarId(clienteId);
        return repository.findByCliente_Id(clienteId);
    }

    @Transactional
    public Pedido adicionarItem(Long pedidoId, Long produtoId, int quantidade)
            throws PedidoNaoEncontradoException, ProdutoNaoEncontrado,
            PedidoInvalidoException, EstoqueInsuficienteException {
        Pedido pedido = buscarPorId(pedidoId);
        var produto = produtoRepository.findByIdAndAtivoTrue(produtoId)
                .orElseThrow(() -> new ProdutoNaoEncontrado(String.valueOf(produtoId)));
        pedido.addItem(produto, quantidade);
        return repository.save(pedido);
    }

    @Transactional(readOnly = true)
    public List<Pedido> listarPorSituacao(SituacaoPedido situacao) {
        if (situacao == null) {
            throw new IllegalArgumentException("Situação do pedido é obrigatória.");
        }
        return repository.findBySituacao(situacao);
    }

    @Transactional(rollbackFor = Exception.class)
    public Pedido finalizarPagamento(Pedido pedido, FormaPagamento formaPagamento,
                                     AutorizadorPagamento autorizador)
            throws PedidoInvalidoException, PagamentoRecusadoException {
        pedido.realizarPagamento(formaPagamento, autorizador);
        return repository.save(pedido);
    }

    @Transactional(rollbackFor = Exception.class)
    public Pedido finalizarPagamento(Long pedidoId, FormaPagamento formaPagamento,
                                     AutorizadorPagamento autorizador)
            throws PedidoNaoEncontradoException, PedidoInvalidoException, PagamentoRecusadoException {
        return finalizarPagamento(buscarPorId(pedidoId), formaPagamento, autorizador);
    }

    @Transactional(rollbackFor = Exception.class)
    public Pedido finalizarPagamento(Long pedidoId, FormaPagamento formaPagamento)
            throws PedidoNaoEncontradoException, PedidoInvalidoException, PagamentoRecusadoException {
        // shortcut: o domínio ainda não possui gateway externo; substituir antes de produção.
        return finalizarPagamento(pedidoId, formaPagamento, pagamento -> true);
    }

    @Transactional
    public Pedido cancelar(Long pedidoId) throws PedidoNaoEncontradoException, PedidoInvalidoException {
        Pedido pedido = buscarPorId(pedidoId);
        pedido.cancelarPedido();
        return repository.save(pedido);
    }

    @Transactional
    public void remover(Pedido pedido) throws PedidoInvalidoException {
        if (pedido == null) {
            throw new IllegalArgumentException("Pedido não informado.");
        }
        if (pedido.getSituacao() == SituacaoPedido.PAGO) {
            throw new PedidoInvalidoException("Pedido pago não pode ser excluído.");
        }
        repository.delete(pedido);
    }

    private void validarId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID do pedido inválido.");
        }
    }
}

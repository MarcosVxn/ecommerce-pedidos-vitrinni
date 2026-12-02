package com.ecommerce.pedidos.vitrinni.service;

import com.ecommerce.pedidos.vitrinni.model.Client.Cliente;
import com.ecommerce.pedidos.vitrinni.model.Client.Endereco;
import com.ecommerce.pedidos.vitrinni.model.Order.Pedido;
import com.ecommerce.pedidos.vitrinni.model.Order.SituacaoPedido;
import com.ecommerce.pedidos.vitrinni.model.Payment.Pix;
import com.ecommerce.pedidos.vitrinni.model.Payment.TipoChavePix;
import com.ecommerce.pedidos.vitrinni.model.Product.Produto;
import com.ecommerce.pedidos.vitrinni.repository.ClienteRepository;
import com.ecommerce.pedidos.vitrinni.repository.PedidoRepository;
import com.ecommerce.pedidos.vitrinni.repository.ProdutoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Casos de uso dos Services")
class ServiceUnitTest {
    @Mock
    private ProdutoRepository produtoRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private PedidoRepository pedidoRepository;

    @InjectMocks
    private ProdutoService produtoService;

    @InjectMocks
    private ClienteService clienteService;

    @Test
    @DisplayName("ProdutoService atualiza sem mutação no Controller")
    void atualizaProduto() throws Exception {
        Produto existente = produto("P1", "Antigo", 5);
        Produto dados = produto("P1", "Novo", 8);
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(produtoRepository.save(any(Produto.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Produto resultado = produtoService.atualizar(1L, dados);

        assertEquals("Novo", resultado.getNome());
        assertEquals(8, resultado.getQuantidadeEmEstoque());
    }

    @Test
    @DisplayName("ClienteService centraliza PATCH de e-mail")
    void atualizaEmail() throws Exception {
        Cliente cliente = cliente();
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Cliente resultado = clienteService.atualizarEmail(1L, "novo@example.com");

        assertSame(cliente, resultado);
        assertEquals("novo@example.com", resultado.getEmail());
    }

    @Test
    @DisplayName("PedidoService adiciona item e baixa estoque na transação")
    void adicionaItem() throws Exception {
        PedidoRepository pedidoRepo = pedidoRepository;
        ProdutoRepository produtoRepo = produtoRepository;
        PedidoService service = new PedidoService(pedidoRepo, produtoRepo);
        Pedido pedido = new Pedido(1, cliente(), 20261201);
        Produto produto = produto("P1", "Produto", 5);
        when(pedidoRepo.findById(1L)).thenReturn(Optional.of(pedido));
        when(produtoRepo.findByIdAndAtivoTrue(2L)).thenReturn(Optional.of(produto));
        when(pedidoRepo.save(any(Pedido.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Pedido resultado = service.adicionarItem(1L, 2L, 2);

        assertEquals(1, resultado.getItens().size());
        assertEquals(3, produto.getQuantidadeEmEstoque());
    }

    @Test
    @DisplayName("PedidoService finaliza pagamento através do domínio")
    void pagaPedido() throws Exception {
        PedidoService service = new PedidoService(pedidoRepository, produtoRepository);
        Pedido pedido = new Pedido(1, cliente(), 20261201);
        Produto produto = produto("P1", "Produto", 5);
        pedido.addItem(produto, 1);
        when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.finalizarPagamento(1L,
                new Pix(BigDecimal.TEN, LocalDate.now(), "ana@example.com", TipoChavePix.EMAIL));

        assertEquals(SituacaoPedido.PAGO, pedido.getSituacao());
    }

    private Produto produto(String codigo, String nome, int estoque) {
        return new Produto(codigo, nome, "Descrição", BigDecimal.TEN, estoque);
    }

    private Cliente cliente() {
        return new Cliente("Ana", "12345678900", "ana@example.com", "11999999999",
                new Endereco("Rua A", "10", "Centro", "São Paulo", "SP", "01000-000"));
    }
}

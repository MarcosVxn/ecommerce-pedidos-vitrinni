package com.ecommerce.pedidos.vitrinni.model.Order;

import com.ecommerce.pedidos.vitrinni.exceptions.EstoqueInsuficienteException;
import com.ecommerce.pedidos.vitrinni.exceptions.PagamentoRecusadoException;
import com.ecommerce.pedidos.vitrinni.exceptions.PedidoInvalidoException;
import com.ecommerce.pedidos.vitrinni.model.Client.Cliente;
import com.ecommerce.pedidos.vitrinni.model.Client.Endereco;
import com.ecommerce.pedidos.vitrinni.model.Payment.AutorizadorPagamento;
import com.ecommerce.pedidos.vitrinni.model.Payment.Pix;
import com.ecommerce.pedidos.vitrinni.model.Payment.TipoChavePix;
import com.ecommerce.pedidos.vitrinni.model.Product.Produto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Pedido")
class PedidoTest {
    private Cliente cliente;
    private Produto produto;

    @BeforeEach
    void prepararCenario() {
        Endereco endereco = new Endereco("Rua A", "10", "Centro", "São Paulo", "SP", "01000-000");
        cliente = new Cliente("Ana", "12345678900", "ana@exemplo.com", "11999999999", endereco);
        produto = new Produto("P1", "Produto", "Descrição", new BigDecimal("10.00"), 5);
    }

    @Test
    @DisplayName("cria pedido aberto")
    void criaPedidoValido() {
        Pedido pedido = new Pedido(1, cliente, 20261127);

        assertAll(
                () -> assertEquals(1, pedido.getNumero()),
                () -> assertSame(cliente, pedido.getCliente()),
                () -> assertEquals(SituacaoPedido.ABERTO, pedido.getSituacao()),
                () -> assertTrue(pedido.getItens().isEmpty()),
                () -> assertEquals(BigDecimal.ZERO, pedido.calcularValorTotal())
        );
    }

    @Test
    @DisplayName("adiciona item e baixa estoque")
    void adicionaItem() throws Exception {
        Pedido pedido = pedido();

        pedido.addItem(produto, 2);

        assertAll(
                () -> assertEquals(1, pedido.getItens().size()),
                () -> assertEquals(new BigDecimal("20.00"), pedido.calcularValorTotal()),
                () -> assertEquals(3, produto.getQuantidadeEmEstoque())
        );
    }

    @Test
    @DisplayName("não adiciona item quando falta estoque")
    void estoqueInsuficiente() throws Exception {
        Pedido pedido = pedido();

        assertThrows(EstoqueInsuficienteException.class, () -> pedido.addItem(produto, 6));
        assertAll(
                () -> assertTrue(pedido.getItens().isEmpty()),
                () -> assertEquals(BigDecimal.ZERO, pedido.calcularValorTotal()),
                () -> assertEquals(5, produto.getQuantidadeEmEstoque())
        );
    }

    @Test
    @DisplayName("remove item e repõe estoque")
    void removeItem() throws Exception {
        Pedido pedido = pedido();
        pedido.addItem(produto, 2);
        ItemPedido item = pedido.getItens().get(0);

        pedido.removeItem(item);

        assertAll(
                () -> assertTrue(pedido.getItens().isEmpty()),
                () -> assertEquals(5, produto.getQuantidadeEmEstoque())
        );
    }

    @Test
    @DisplayName("protege a lista de itens")
    void protegeLista() {
        Pedido pedido = pedido();

        assertThrows(UnsupportedOperationException.class, () -> pedido.getItens().clear());
    }

    @Test
    @DisplayName("paga pedido com valor exato")
    void pagaPedido() throws Exception {
        Pedido pedido = pedido();
        pedido.addItem(produto, 2);
        Pix pix = pix(new BigDecimal("20.00"));
        AutorizadorPagamento autorizador = pagamento -> true;

        pedido.realizarPagamento(pix, autorizador);

        assertAll(
                () -> assertEquals(SituacaoPedido.PAGO, pedido.getSituacao()),
                () -> assertSame(pix, pedido.getFormaPagamento()),
                () -> assertEquals(3, produto.getQuantidadeEmEstoque())
        );
    }

    @Test
    @DisplayName("recusa pagamento sem itens")
    void pagamentoSemItens() {
        Pedido pedido = pedido();
        AutorizadorPagamento autorizador = mock(AutorizadorPagamento.class);

        assertThrows(PedidoInvalidoException.class, () -> pedido.realizarPagamento(pix(BigDecimal.ONE), autorizador));
        verifyNoInteractions(autorizador);
        assertEquals(SituacaoPedido.ABERTO, pedido.getSituacao());
    }

    @Test
    @DisplayName("recusa valor divergente sem chamar autorizador")
    void valorDivergente() throws Exception {
        Pedido pedido = pedido();
        pedido.addItem(produto, 2);
        AutorizadorPagamento autorizador = mock(AutorizadorPagamento.class);

        assertThrows(IllegalArgumentException.class, () -> pedido.realizarPagamento(pix(new BigDecimal("19.99")), autorizador));
        verifyNoInteractions(autorizador);
        assertEquals(SituacaoPedido.ABERTO, pedido.getSituacao());
    }

    @Test
    @DisplayName("mantém estado quando pagamento é recusado")
    void pagamentoRecusado() throws Exception {
        Pedido pedido = pedido();
        pedido.addItem(produto, 2);
        AutorizadorPagamento autorizador = mock(AutorizadorPagamento.class);
        when(autorizador.autorizar(any())).thenReturn(false);

        assertThrows(PagamentoRecusadoException.class, () -> pedido.realizarPagamento(pix(new BigDecimal("20.00")), autorizador));
        assertAll(
                () -> assertEquals(SituacaoPedido.ABERTO, pedido.getSituacao()),
                () -> assertNull(pedido.getFormaPagamento()),
                () -> assertEquals(3, produto.getQuantidadeEmEstoque())
        );
        verify(autorizador).autorizar(any());
    }

    @Test
    @DisplayName("cancela pedido e repõe estoque")
    void cancelaPedido() throws Exception {
        Pedido pedido = pedido();
        pedido.addItem(produto, 2);

        pedido.cancelarPedido();

        assertAll(
                () -> assertEquals(SituacaoPedido.CANCELADO, pedido.getSituacao()),
                () -> assertEquals(5, produto.getQuantidadeEmEstoque())
        );
    }

    @Test
    @DisplayName("bloqueia operações após pagamento ou cancelamento")
    void bloqueiaPedidoEncerrado() throws Exception {
        Pedido pago = pedido();
        pago.addItem(produto, 1);
        pago.realizarPagamento(pix(new BigDecimal("10.00")), pagamento -> true);
        Pedido cancelado = pedido();
        cancelado.cancelarPedido();

        assertAll(
                () -> assertThrows(PedidoInvalidoException.class, () -> pago.addItem(produto, 1)),
                () -> assertThrows(PedidoInvalidoException.class, pago::cancelarPedido),
                () -> assertThrows(PedidoInvalidoException.class, () -> cancelado.realizarPagamento(pix(BigDecimal.ONE), pagamento -> true))
        );
    }

    @Test
    @DisplayName("recusa construtor inválido e item nulo")
    void recusaDadosInvalidos() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> new Pedido(0, cliente, 1)),
                () -> assertThrows(IllegalArgumentException.class, () -> new Pedido(1, null, 1)),
                () -> assertThrows(IllegalArgumentException.class, () -> pedido().addItem(null, 1)),
                () -> assertThrows(IllegalArgumentException.class, () -> pedido().removeItem(null))
        );
    }

    private Pedido pedido() {
        return new Pedido(1, cliente, 20261127);
    }

    private Pix pix(BigDecimal valor) {
        return new Pix(valor, LocalDate.now(), "12345678900", TipoChavePix.CPF);
    }
}

package com.ecommerce.pedidos.vitrinni.model.Order;

import com.ecommerce.pedidos.vitrinni.model.Product.Produto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ItemPedido")
class ItemPedidoTest {
    @Test
    @DisplayName("cria item e calcula total")
    void criaItem() {
        Produto produto = produto();
        ItemPedido item = new ItemPedido(produto, 3, new BigDecimal("12.50"));

        assertAll(
                () -> assertSame(produto, item.getProduto()),
                () -> assertEquals(3, item.getQuantidade()),
                () -> assertEquals(new BigDecimal("12.50"), item.getPreco()),
                () -> assertEquals(new BigDecimal("37.50"), item.calcularValorTotal())
        );
    }

    @Test
    @DisplayName("recusa produto nulo")
    void recusaProdutoNulo() {
        assertThrows(IllegalArgumentException.class, () -> new ItemPedido(null, 1, BigDecimal.ONE));
    }

    @Test
    @DisplayName("recusa quantidade inválida")
    void recusaQuantidadeInvalida() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> new ItemPedido(produto(), 0, BigDecimal.ONE)),
                () -> assertThrows(IllegalArgumentException.class, () -> new ItemPedido(produto(), -1, BigDecimal.ONE))
        );
    }

    @Test
    @DisplayName("recusa preço inválido")
    void recusaPrecoInvalido() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> new ItemPedido(produto(), 1, null)),
                () -> assertThrows(IllegalArgumentException.class, () -> new ItemPedido(produto(), 1, BigDecimal.ZERO))
        );
    }

    private Produto produto() {
        return new Produto("P1", "Produto", "Descrição", new BigDecimal("10.00"), 5);
    }
}

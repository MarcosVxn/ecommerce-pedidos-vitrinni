package com.ecommerce.pedidos.vitrinni.model.Product;

import com.ecommerce.pedidos.vitrinni.exceptions.EstoqueInsuficienteException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Produto")
class ProdutoTest {

    @Test
    @DisplayName("cria produto válido e mantém texto aparado")
    void criaProdutoValido() {
        Produto produto = new Produto("  P1 ", "  Teclado ", "descrição", new BigDecimal("10.00"), 5);

        assertAll(
                () -> assertEquals("P1", produto.getCodigo()),
                () -> assertEquals("Teclado", produto.getNome()),
                () -> assertEquals(new BigDecimal("10.00"), produto.getPreco()),
                () -> assertEquals(5, produto.getQuantidadeEmEstoque()),
                () -> assertTrue(produto.isAtivo())
        );
    }

    @Test
    @DisplayName("baixa estoque disponível")
    void baixaEstoque() throws EstoqueInsuficienteException {
        Produto produto = produto(5);

        produto.baixarEstoque(2);

        assertEquals(3, produto.getQuantidadeEmEstoque());
    }

    @Test
    @DisplayName("repõe estoque")
    void repoeEstoque() {
        Produto produto = produto(3);

        produto.reporEstoque(4);

        assertEquals(7, produto.getQuantidadeEmEstoque());
    }

    @Test
    @DisplayName("permite estoque inicial zero")
    void permiteEstoqueZero() {
        assertEquals(0, produto(0).getQuantidadeEmEstoque());
    }

    @Test
    @DisplayName("recusa baixa acima do estoque sem alterar saldo")
    void recusaEstoqueInsuficiente() {
        Produto produto = produto(2);

        assertThrows(EstoqueInsuficienteException.class, () -> produto.baixarEstoque(3));
        assertEquals(2, produto.getQuantidadeEmEstoque());
    }

    @Test
    @DisplayName("recusa dados inválidos")
    void recusaDadosInvalidos() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> new Produto("", "nome", "desc", BigDecimal.ONE, 1)),
                () -> assertThrows(IllegalArgumentException.class, () -> new Produto("P1", "", "desc", BigDecimal.ONE, 1)),
                () -> assertThrows(IllegalArgumentException.class, () -> new Produto("P1", "nome", "desc", BigDecimal.ZERO, 1)),
                () -> assertThrows(IllegalArgumentException.class, () -> new Produto("P1", "nome", "desc", BigDecimal.ONE, -1)),
                () -> assertThrows(IllegalArgumentException.class, () -> produto(1).baixarEstoque(0)),
                () -> assertThrows(IllegalArgumentException.class, () -> produto(1).reporEstoque(0))
        );
    }

    @Test
    @DisplayName("imagemUrl é opcional, aparada e só aceita http(s)")
    void imagemUrl() {
        Produto produto = produto(1);
        assertNull(produto.getImagemUrl());

        produto.setImagemUrl("  https://cdn.exemplo.com/p1.jpg ");
        assertEquals("https://cdn.exemplo.com/p1.jpg", produto.getImagemUrl());

        produto.setImagemUrl("   ");
        assertNull(produto.getImagemUrl());

        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> produto.setImagemUrl("ftp://exemplo.com/a.jpg")),
                () -> assertThrows(IllegalArgumentException.class, () -> produto.setImagemUrl("javascript:alert(1)")),
                () -> assertThrows(IllegalArgumentException.class, () -> produto.setImagemUrl("foto.jpg")),
                () -> assertThrows(IllegalArgumentException.class, () -> produto.setImagemUrl("https://")),
                () -> assertThrows(IllegalArgumentException.class, () -> produto.setImagemUrl("https://a.com/" + "x".repeat(1000)))
        );
    }

    private Produto produto(int estoque) {
        return new Produto("P1", "Produto", "Descrição", new BigDecimal("10.00"), estoque);
    }
}

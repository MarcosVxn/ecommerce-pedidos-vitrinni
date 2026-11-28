package com.ecommerce.pedidos.vitrinni.repository;

import com.ecommerce.pedidos.vitrinni.model.Client.Cliente;
import com.ecommerce.pedidos.vitrinni.model.Client.Endereco;
import com.ecommerce.pedidos.vitrinni.model.Order.Pedido;
import com.ecommerce.pedidos.vitrinni.model.Order.SituacaoPedido;
import com.ecommerce.pedidos.vitrinni.model.Product.Produto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("Repositórios JPA")
class RepositoryIT {
    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private PedidoRepository pedidoRepository;

    @Test
    @DisplayName("persiste e consulta produto ativo")
    void persisteProduto() {
        Produto salvo = produtoRepository.saveAndFlush(produto());

        assertAll(
                () -> assertNotNull(salvo.getId()),
                () -> assertTrue(produtoRepository.findByCodigoAndAtivoTrue("P1").isPresent()),
                () -> assertEquals(1, produtoRepository.findAllByAtivoTrue().size())
        );
    }

    @Test
    @DisplayName("persiste pedido com itens em cascata")
    void persistePedidoComItens() throws Exception {
        Produto produto = produtoRepository.saveAndFlush(produto());
        Cliente cliente = clienteRepository.saveAndFlush(cliente());
        Pedido pedido = new Pedido(1, cliente, 20261127);
        pedido.addItem(produto, 2);

        Pedido salvo = pedidoRepository.saveAndFlush(pedido);

        assertAll(
                () -> assertNotNull(salvo.getId()),
                () -> assertEquals(SituacaoPedido.ABERTO, pedidoRepository.findById(salvo.getId()).orElseThrow().getSituacao()),
                () -> assertEquals(1, salvo.getItens().size()),
                () -> assertEquals(3, produto.getQuantidadeEmEstoque())
        );
    }

    @Test
    @DisplayName("filtra produto inativo")
    void filtraProdutoInativo() {
        Produto produto = produtoRepository.saveAndFlush(produto());
        produto.setAtivo(false);
        produtoRepository.saveAndFlush(produto);

        assertAll(
                () -> assertTrue(produtoRepository.findByIdAndAtivoTrue(produto.getId()).isEmpty()),
                () -> assertTrue(produtoRepository.findAllByAtivoTrue().isEmpty())
        );
    }

    private Produto produto() {
        return new Produto("P1", "Produto", "Descrição", new BigDecimal("10.00"), 5);
    }

    private Cliente cliente() {
        return new Cliente("Ana", "12345678900", "ana@exemplo.com", "11999999999",
                new Endereco("Rua A", "10", "Centro", "São Paulo", "SP", "01000-000"));
    }
}

package com.ecommerce.pedidos.vitrinni.service;

import com.ecommerce.pedidos.vitrinni.exceptions.ClienteNaoEncontradoException;
import com.ecommerce.pedidos.vitrinni.exceptions.ProdutoNaoEncontrado;
import com.ecommerce.pedidos.vitrinni.model.Client.Cliente;
import com.ecommerce.pedidos.vitrinni.model.Client.Endereco;
import com.ecommerce.pedidos.vitrinni.model.Product.Produto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Fluxos de cadastro em memória")
class ServiceIT {
    private Produto produto;
    private Cliente cliente;

    @BeforeEach
    void prepararCenario() {
        produto = new Produto("P1", "Produto", "Descrição", BigDecimal.TEN, 5);
        cliente = new Cliente("Ana", "12345678900", "ana@exemplo.com", "11999999999",
                new Endereco("Rua A", "10", "Centro", "São Paulo", "SP", "01000-000"));
    }

    @Test
    @DisplayName("cadastra, consulta e recusa produto duplicado")
    void fluxoProduto() throws Exception {
        ProductCatalog catalog = new ProductCatalog();
        catalog.registerProduct(produto);

        assertAll(
                () -> assertSame(produto, catalog.findByCodigo("P1")),
                () -> assertThrows(IllegalArgumentException.class, () -> catalog.registerProduct(produto)),
                () -> assertThrows(ProdutoNaoEncontrado.class, () -> catalog.findByCodigo("P2")),
                () -> assertThrows(IllegalArgumentException.class, () -> catalog.findByCodigo(" "))
        );
    }

    @Test
    @DisplayName("cadastra, consulta e recusa cliente duplicado")
    void fluxoCliente() throws Exception {
        CustomerService service = new CustomerService();
        service.registerCustomer(cliente);

        assertAll(
                () -> assertSame(cliente, service.findCustomerByDocument(" 12345678900 ")),
                () -> assertThrows(IllegalArgumentException.class, () -> service.registerCustomer(cliente)),
                () -> assertThrows(ClienteNaoEncontradoException.class, () -> service.findCustomerByDocument("00000000000")),
                () -> assertThrows(IllegalArgumentException.class, () -> service.findCustomerByDocument("abc"))
        );
    }
}

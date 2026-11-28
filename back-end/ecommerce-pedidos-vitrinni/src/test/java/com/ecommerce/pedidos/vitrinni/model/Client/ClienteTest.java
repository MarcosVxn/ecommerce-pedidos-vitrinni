package com.ecommerce.pedidos.vitrinni.model.Client;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Cliente")
class ClienteTest {
    private Endereco endereco;

    @BeforeEach
    void prepararEndereco() {
        endereco = new Endereco("Rua A", "10", "Centro", "São Paulo", "sp", "01000-000");
    }

    @Test
    @DisplayName("cria cliente e expõe sua identificação")
    void criaClienteValido() {
        Cliente cliente = cliente();

        assertAll(
                () -> assertEquals("Ana", cliente.getNome()),
                () -> assertEquals("12345678900", cliente.getDocumento()),
                () -> assertEquals("ana@exemplo.com", cliente.getEmail()),
                () -> assertEquals("11999999999", cliente.getTelefone()),
                () -> assertSame(endereco, cliente.getEndereco()),
                () -> assertEquals("12345678900", cliente.getIdentificacao())
        );
    }

    @Test
    @DisplayName("atualiza dados válidos")
    void atualizaDados() {
        Cliente cliente = cliente();
        cliente.setEmail("novo@exemplo.com");
        cliente.setTelefone("1133333333");
        Endereco novo = new Endereco("Rua B", "20", "Sé", "São Paulo", "SP", "01000-001");
        cliente.setEndereco(novo);

        assertAll(
                () -> assertEquals("novo@exemplo.com", cliente.getEmail()),
                () -> assertEquals("1133333333", cliente.getTelefone()),
                () -> assertSame(novo, cliente.getEndereco())
        );
    }

    @Test
    @DisplayName("normaliza nome, documento e estado")
    void normalizaCampos() {
        Cliente cliente = new Cliente("  Ana  ", " 12345678900 ", "ana@exemplo.com", "11999999999", endereco);

        assertAll(
                () -> assertEquals("Ana", cliente.getNome()),
                () -> assertEquals("12345678900", cliente.getDocumento()),
                () -> assertEquals("SP", endereco.getEstado())
        );
    }

    @Test
    @DisplayName("recusa dados inválidos")
    void recusaDadosInvalidos() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> new Cliente("", "12345678900", "a@b.com", "11999999999", endereco)),
                () -> assertThrows(IllegalArgumentException.class, () -> new Cliente("Ana", "123", "a@b.com", "11999999999", endereco)),
                () -> assertThrows(IllegalArgumentException.class, () -> new Cliente("Ana", "12345678900", "invalido", "11999999999", endereco)),
                () -> assertThrows(IllegalArgumentException.class, () -> new Cliente("Ana", "12345678900", "a@b.com", "abc", endereco)),
                () -> assertThrows(IllegalArgumentException.class, () -> new Cliente("Ana", "12345678900", "a@b.com", "11999999999", null))
        );
    }

    private Cliente cliente() {
        return new Cliente("Ana", "12345678900", "ana@exemplo.com", "11999999999", endereco);
    }
}

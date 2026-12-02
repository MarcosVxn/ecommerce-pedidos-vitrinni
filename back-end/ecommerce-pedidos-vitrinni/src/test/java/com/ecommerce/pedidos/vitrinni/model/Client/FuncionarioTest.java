package com.ecommerce.pedidos.vitrinni.model.Client;

import com.ecommerce.pedidos.vitrinni.model.Employee.Cargo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Funcionário")
class FuncionarioTest {
    @Test
    @DisplayName("cria funcionário válido")
    void criaFuncionario() {
        Funcionario funcionario = new Funcionario("Bruno", "12345678900", "MAT-1", Cargo.VENDEDOR);

        assertAll(
                () -> assertEquals("Bruno", funcionario.getNome()),
                () -> assertEquals("12345678900", funcionario.getDocumento()),
                () -> assertEquals("MAT-1", funcionario.getMatricula()),
                () -> assertEquals(Cargo.VENDEDOR, funcionario.getCargo()),
                () -> assertEquals("MAT-1", funcionario.getIdentificacao())
        );
    }

    @Test
    @DisplayName("aparar matrícula é permitido")
    void aparaMatricula() {
        Funcionario funcionario = new Funcionario("Bruno", "12345678900", " MAT-1 ", Cargo.GERENTE);

        assertEquals("MAT-1", funcionario.getMatricula());
    }

    @Test
    @DisplayName("recusa matrícula e cargo inválidos")
    void recusaDadosInvalidos() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> new Funcionario("Bruno", "12345678900", "", Cargo.VENDEDOR)),
                () -> assertThrows(IllegalArgumentException.class, () -> new Funcionario("Bruno", "12345678900", "MAT-1", null)),
                () -> assertThrows(IllegalArgumentException.class, () -> new Funcionario("Bruno", "abc", "MAT-1", Cargo.VENDEDOR))
        );
    }
}

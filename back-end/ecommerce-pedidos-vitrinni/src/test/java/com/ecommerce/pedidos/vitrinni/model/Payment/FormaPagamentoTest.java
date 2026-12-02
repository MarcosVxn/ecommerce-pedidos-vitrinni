package com.ecommerce.pedidos.vitrinni.model.Payment;

import com.ecommerce.pedidos.vitrinni.exceptions.PagamentoRecusadoException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Formas de pagamento")
class FormaPagamentoTest {
    @Test
    @DisplayName("processa Pix aprovado")
    void pixAprovado() throws Exception {
        Pix pix = new Pix(new BigDecimal("10.00"), LocalDate.now(), "12345678900", TipoChavePix.CPF);
        AutorizadorPagamento autorizador = mock(AutorizadorPagamento.class);
        when(autorizador.autorizar(pix)).thenReturn(true);

        pix.processar(autorizador);

        verify(autorizador).autorizar(pix);
        assertTrue(pix.getResumo().contains("12345678900"));
    }

    @Test
    @DisplayName("valida chaves Pix por tipo")
    void validaPix() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> new Pix(BigDecimal.ONE, LocalDate.now(), "123", TipoChavePix.CPF)),
                () -> assertThrows(IllegalArgumentException.class, () -> new Pix(BigDecimal.ONE, LocalDate.now(), "sem-email", TipoChavePix.EMAIL)),
                () -> assertThrows(IllegalArgumentException.class, () -> new Pix(BigDecimal.ONE, LocalDate.now(), "123", TipoChavePix.TELEFONE)),
                () -> assertThrows(IllegalArgumentException.class, () -> new Pix(BigDecimal.ONE, LocalDate.now(), "123", null))
        );
    }

    @Test
    @DisplayName("processa boleto aprovado e valida vencimento")
    void boletoAprovado() throws Exception {
        Boleto boleto = new Boleto(BigDecimal.ONE, LocalDate.now(), "12345678901234567890123456789012345678901234", LocalDate.now().plusDays(1));
        AutorizadorPagamento autorizador = pagamento -> true;

        boleto.processar(autorizador);

        assertTrue(boleto.getResumo().contains("Vencimento"));
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> new Boleto(BigDecimal.ONE, LocalDate.now(), "123", LocalDate.now().plusDays(1))),
                () -> assertThrows(IllegalArgumentException.class, () -> boleto.setDataDeVencimento(LocalDate.now().minusDays(1)))
        );
    }

    @Test
    @DisplayName("processa cartão e mascara número")
    void cartaoAprovado() throws Exception {
        CartaoCredito cartao = new CartaoCredito(BigDecimal.ONE, LocalDate.now(), "4111 1111 1111 1111", BandeiraCartao.VISA, 2);

        cartao.processar(pagamento -> true);

        assertAll(
                () -> assertTrue(cartao.getResumo().contains("VISA")),
                () -> assertFalse(cartao.getResumo().contains("4111 1111"))
        );
    }

    @Test
    @DisplayName("recusa pagamento e autorizador nulo")
    void recusaPagamento() {
        Pix pix = new Pix(BigDecimal.ONE, LocalDate.now(), "ana@exemplo.com", TipoChavePix.EMAIL);
        AutorizadorPagamento recusador = pagamento -> false;

        assertAll(
                () -> assertThrows(PagamentoRecusadoException.class, () -> pix.processar(recusador)),
                () -> assertThrows(IllegalArgumentException.class, () -> pix.processar(null)),
                () -> assertThrows(IllegalArgumentException.class, () -> new Pix(BigDecimal.ZERO, LocalDate.now(), "ana@exemplo.com", TipoChavePix.EMAIL)),
                () -> assertThrows(IllegalArgumentException.class, () -> new Pix(BigDecimal.ONE, null, "ana@exemplo.com", TipoChavePix.EMAIL))
        );
    }

    @Test
    @DisplayName("valida cartão")
    void validaCartao() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> new CartaoCredito(BigDecimal.ONE, LocalDate.now(), "", BandeiraCartao.VISA, 1)),
                () -> assertThrows(IllegalArgumentException.class, () -> new CartaoCredito(BigDecimal.ONE, LocalDate.now(), "123", BandeiraCartao.VISA, 1)),
                () -> assertThrows(IllegalArgumentException.class, () -> new CartaoCredito(BigDecimal.ONE, LocalDate.now(), "4111111111111111", null, 1)),
                () -> assertThrows(IllegalArgumentException.class, () -> new CartaoCredito(BigDecimal.ONE, LocalDate.now(), "4111111111111111", BandeiraCartao.VISA, 0)),
                () -> assertThrows(IllegalArgumentException.class, () -> new CartaoCredito(BigDecimal.ONE, LocalDate.now(), "4111111111111111", BandeiraCartao.VISA, 13))
        );
    }
}

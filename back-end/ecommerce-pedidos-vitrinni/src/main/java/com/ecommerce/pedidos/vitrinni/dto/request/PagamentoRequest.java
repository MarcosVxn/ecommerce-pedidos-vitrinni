package com.ecommerce.pedidos.vitrinni.dto.request;

import com.ecommerce.pedidos.vitrinni.model.Payment.BandeiraCartao;
import com.ecommerce.pedidos.vitrinni.model.Payment.Boleto;
import com.ecommerce.pedidos.vitrinni.model.Payment.CartaoCredito;
import com.ecommerce.pedidos.vitrinni.model.Payment.FormaPagamento;
import com.ecommerce.pedidos.vitrinni.model.Payment.Pix;
import com.ecommerce.pedidos.vitrinni.model.Payment.TipoChavePix;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PagamentoRequest(
        @NotNull TipoPagamento tipo,
        @NotNull @Positive BigDecimal valor,
        @NotNull LocalDate dataDoPagamento,
        String chavePix,
        TipoChavePix tipoChavePix,
        String codigoDeBarras,
        LocalDate dataDeVencimento,
        String numeroCartao,
        BandeiraCartao bandeira,
        @Min(1) @Max(12) Integer parcelas) {

    public FormaPagamento toDomain() {
        return switch (tipo) {
            case PIX -> new Pix(valor, dataDoPagamento, chavePix, tipoChavePix);
            case BOLETO -> new Boleto(valor, dataDoPagamento, codigoDeBarras, dataDeVencimento);
            case CARTAO -> CartaoCredito.criar(valor, dataDoPagamento, numeroCartao, bandeira,
                    parcelas == null ? 1 : parcelas);
        };
    }
}

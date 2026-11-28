package com.ecommerce.pedidos.vitrinni.dto.request;

import com.ecommerce.pedidos.vitrinni.model.Product.Produto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record ProdutoRequest(
        @NotBlank String codigo,
        @NotBlank String nome,
        String descricao,
        @NotNull @Positive BigDecimal preco,
        @NotNull @PositiveOrZero Integer quantidadeEmEstoque) {

    public Produto toDomain() {
        return new Produto(codigo, nome, descricao, preco, quantidadeEmEstoque);
    }
}

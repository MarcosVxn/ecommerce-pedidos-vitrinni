package com.ecommerce.pedidos.vitrinni.dto.request;

import com.ecommerce.pedidos.vitrinni.model.Product.Produto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProdutoRequest(
        @NotBlank String codigo,
        @NotBlank String nome,
        String descricao,
        @NotNull @Positive BigDecimal preco,
        @NotNull @PositiveOrZero Integer quantidadeEmEstoque,
        // Opcional: ausente, null ou "" = sem imagem.
        @Size(max = 1000) @Pattern(regexp = "(?i)^\\s*(https?://\\S+)?\\s*$", message = "deve ser uma URL http ou https")
        String imagemUrl) {

    public Produto toDomain() {
        Produto produto = new Produto(codigo, nome, descricao, preco, quantidadeEmEstoque);
        produto.setImagemUrl(imagemUrl);
        return produto;
    }
}

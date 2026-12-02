package com.ecommerce.pedidos.vitrinni.dto.response;

import com.ecommerce.pedidos.vitrinni.model.Product.Produto;

import java.math.BigDecimal;

public record ProdutoResponse(Long id, String codigo, String nome, String descricao,
                              BigDecimal preco, int estoque, boolean ativo, String imagemUrl) {
    public static ProdutoResponse from(Produto produto) {
        return new ProdutoResponse(produto.getId(), produto.getCodigo(), produto.getNome(),
                produto.getDescricao(), produto.getPreco(), produto.getQuantidadeEmEstoque(), produto.isAtivo(),
                produto.getImagemUrl());
    }
}

package com.ecommerce.pedidos.vitrinni.dto.response;

import com.ecommerce.pedidos.vitrinni.model.Order.ItemPedido;

import java.math.BigDecimal;

public record ItemPedidoResponse(Long id, Long produtoId, int quantidade, BigDecimal preco,
                                 BigDecimal total) {
    public static ItemPedidoResponse from(ItemPedido item) {
        return new ItemPedidoResponse(item.getId(), item.getProduto().getId(), item.getQuantidade(),
                item.getPreco(), item.calcularValorTotal());
    }
}

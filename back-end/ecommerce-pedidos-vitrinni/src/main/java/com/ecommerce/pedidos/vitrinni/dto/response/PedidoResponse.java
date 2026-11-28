package com.ecommerce.pedidos.vitrinni.dto.response;

import com.ecommerce.pedidos.vitrinni.model.Order.Pedido;
import com.ecommerce.pedidos.vitrinni.model.Order.SituacaoPedido;

import java.math.BigDecimal;
import java.util.List;

public record PedidoResponse(Long id, int numero, Long clienteId, int data, SituacaoPedido situacao,
                             BigDecimal total, List<ItemPedidoResponse> itens) {
    public static PedidoResponse from(Pedido pedido) {
        return new PedidoResponse(pedido.getId(), pedido.getNumero(), pedido.getCliente().getId(),
                pedido.getData(), pedido.getSituacao(), pedido.calcularValorTotal(),
                pedido.getItens().stream().map(ItemPedidoResponse::from).toList());
    }
}

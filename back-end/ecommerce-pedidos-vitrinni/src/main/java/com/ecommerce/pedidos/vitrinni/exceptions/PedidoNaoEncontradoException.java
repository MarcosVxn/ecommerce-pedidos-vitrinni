package com.ecommerce.pedidos.vitrinni.exceptions;

public class PedidoNaoEncontradoException extends ECommerceException {
    public PedidoNaoEncontradoException(String id) {
        super("Pedido não encontrado. ID: " + id);
    }
}

package com.ecommerce.pedidos.vitrinni.dto.request;

import com.ecommerce.pedidos.vitrinni.model.Client.Cliente;
import com.ecommerce.pedidos.vitrinni.model.Order.Pedido;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PedidoRequest(
        @NotNull @Positive Integer numero,
        @NotNull @Positive Long clienteId,
        @NotNull Integer data) {

    public Pedido toDomain(Cliente cliente) {
        return new Pedido(numero, cliente, data);
    }
}

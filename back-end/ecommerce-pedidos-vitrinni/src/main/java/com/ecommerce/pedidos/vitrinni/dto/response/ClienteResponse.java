package com.ecommerce.pedidos.vitrinni.dto.response;

import com.ecommerce.pedidos.vitrinni.model.Client.Cliente;

public record ClienteResponse(Long id, String nome, String documento, String email, String telefone,
                              EnderecoResponse endereco) {
    public static ClienteResponse from(Cliente cliente) {
        return new ClienteResponse(cliente.getId(), cliente.getNome(), cliente.getDocumento(),
                cliente.getEmail(), cliente.getTelefone(), EnderecoResponse.from(cliente.getEndereco()));
    }
}

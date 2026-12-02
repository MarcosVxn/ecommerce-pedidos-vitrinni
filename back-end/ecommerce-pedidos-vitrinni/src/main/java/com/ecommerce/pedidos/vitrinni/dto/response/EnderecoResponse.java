package com.ecommerce.pedidos.vitrinni.dto.response;

import com.ecommerce.pedidos.vitrinni.model.Client.Endereco;

public record EnderecoResponse(String logradouro, String numero, String bairro, String cidade,
                               String estado, String cep) {
    public static EnderecoResponse from(Endereco endereco) {
        return new EnderecoResponse(endereco.getLogradouro(), endereco.getNumero(), endereco.getBairro(),
                endereco.getCidade(), endereco.getEstado(), endereco.getCep());
    }
}

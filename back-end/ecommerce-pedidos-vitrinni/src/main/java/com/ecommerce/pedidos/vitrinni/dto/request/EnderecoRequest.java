package com.ecommerce.pedidos.vitrinni.dto.request;

import com.ecommerce.pedidos.vitrinni.model.Client.Endereco;
import jakarta.validation.constraints.NotBlank;

public record EnderecoRequest(
        @NotBlank String logradouro,
        @NotBlank String numero,
        @NotBlank String bairro,
        @NotBlank String cidade,
        @NotBlank String estado,
        @NotBlank String cep) {

    public Endereco toDomain() {
        return new Endereco(logradouro, numero, bairro, cidade, estado, cep);
    }
}

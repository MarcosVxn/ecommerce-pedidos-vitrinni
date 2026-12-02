package com.ecommerce.pedidos.vitrinni.dto.request;

import com.ecommerce.pedidos.vitrinni.model.Client.Cliente;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ClienteRequest(
        @NotBlank String nome,
        @NotBlank String documento,
        @NotBlank @Email String email,
        @NotBlank String telefone,
        @NotNull @Valid EnderecoRequest endereco) {

    public Cliente toDomain() {
        return new Cliente(nome, documento, email, telefone, endereco.toDomain());
    }
}

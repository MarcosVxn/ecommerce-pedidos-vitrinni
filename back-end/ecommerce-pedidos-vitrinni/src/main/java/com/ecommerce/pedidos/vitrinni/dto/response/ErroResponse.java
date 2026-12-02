package com.ecommerce.pedidos.vitrinni.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErroResponse(int status, String erro, String mensagem, String caminho,
                           Instant instante, List<CampoInvalido> campos) {
}

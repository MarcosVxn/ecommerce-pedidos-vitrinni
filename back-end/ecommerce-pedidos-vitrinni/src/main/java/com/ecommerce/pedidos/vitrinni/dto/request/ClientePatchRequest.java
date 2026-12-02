package com.ecommerce.pedidos.vitrinni.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record ClientePatchRequest(
        @Email @Size(min = 3, max = 160) String email) {
}

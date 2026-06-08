package com.poo3.authserver.usuarios.requests;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
    @NotBlank
    String email,

    @NotBlank
    String senha
) {
}

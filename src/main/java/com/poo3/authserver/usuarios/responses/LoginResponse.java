package com.poo3.authserver.usuarios.responses;

public record LoginResponse(
    String token,
    UsuarioResponse usuario
) {
}

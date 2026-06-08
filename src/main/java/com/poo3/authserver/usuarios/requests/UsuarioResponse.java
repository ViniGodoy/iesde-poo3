package com.poo3.authserver.usuarios.requests;

import com.poo3.authserver.usuarios.Usuario;

public record UsuarioResponse(
    Long id,
    String nome,
    String email
) {
    public UsuarioResponse(Usuario u) {
        this(u.getId(), u.getNome(), u.getEmail());
    }
}

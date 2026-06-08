package com.poo3.authserver.usuarios.requests;

import com.poo3.authserver.usuarios.Usuario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UsuarioRequest(
    @NotBlank @Size(max = 50)
    String nome,

    @NotNull @Email
    String email,

    @NotNull @Size(min = 8, max = 25)
    String senha
) {
    public Usuario toUsuario() {
        final var u = new Usuario();
        u.setNome(nome);
        u.setEmail(email);
        u.setSenha(senha);
        return u;
    }
}

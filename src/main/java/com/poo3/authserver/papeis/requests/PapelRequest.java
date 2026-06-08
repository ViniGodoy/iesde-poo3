package com.poo3.authserver.papeis.requests;

import com.poo3.authserver.papeis.Papel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record PapelRequest(
    @NotNull @Pattern(regexp = "^[A-Z][A-Z0-9_-]+$")
    String nome,

    @NotBlank
    String descricao
) {
    public Papel toPapel() {
        final var papel = new Papel();
        papel.setNome(nome);
        papel.setDescricao(descricao);
        return papel;
    }
}

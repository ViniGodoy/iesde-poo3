package com.poo3.authserver.security;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.poo3.authserver.papeis.Papel;
import com.poo3.authserver.usuarios.Usuario;
import org.springframework.stereotype.Component;

import java.util.SortedSet;
import java.util.TreeSet;
import java.util.stream.Collectors;

@Component
public record UsuarioToken(
    Long id,
    String nome,
    SortedSet<String> papeis
) {
    UsuarioToken() {
        this(0L, "", new TreeSet<>());
    }
    UsuarioToken(Usuario usuario) {
        this(usuario.getId(), usuario.getNome(),
            usuario.getPapeis().stream()
                .map(Papel::getNome)
                .collect(Collectors.toCollection(TreeSet::new))
        );
    }

    @JsonIgnore
    public boolean isAdmin() {
        return this.papeis.contains("ADMIN");
    }
}
package com.poo3.authserver.usuarios;

import com.poo3.authserver.papeis.Papel;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

import java.util.HashSet;
import java.util.Set;

@Data
@RequiredArgsConstructor
@Entity
public class Usuario {
    @Id
    @GeneratedValue
    private Long id = null;

    @Column(nullable = false)
    private String nome;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String senha;

    @ManyToMany
    @JoinTable(
        name = "UsuarioPapel",
        joinColumns = @JoinColumn(name = "idUsuario"),
        inverseJoinColumns = @JoinColumn(name = "idPapel")
    )
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Set<Papel> papeis = new HashSet<>();
}

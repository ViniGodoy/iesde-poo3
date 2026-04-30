package com.poo3.authserver.papeis;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Data;

@Entity
@Data
public class Papel {
    @Id
    @GeneratedValue
    private Long id = null;

    @Column(nullable = false, unique = true)
    private String nome = "";
    private String descricao = "";

    public void setNome(String nome) {
        this.nome = nome.trim().toUpperCase();
    }
}

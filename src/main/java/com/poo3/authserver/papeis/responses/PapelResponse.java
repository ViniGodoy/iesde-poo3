package com.poo3.authserver.papeis.responses;

import com.poo3.authserver.papeis.Papel;

public record PapelResponse(
    String nome,
    String descricao
) {
    public PapelResponse(Papel papel) {
        this(papel.getNome(), papel.getDescricao());
    }
}

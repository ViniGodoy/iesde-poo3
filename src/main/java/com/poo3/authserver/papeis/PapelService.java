package com.poo3.authserver.papeis;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PapelService {
    private final PapelRepository repo;

    public List<Papel> listar() {
        return repo.findAll();
    }

    public Optional<Papel> buscarPorNome(String nome) {
        return repo.findByNome(nome.toUpperCase());
    }

    public Optional<Papel> inserir(Papel papel) {
        papel.setNome(papel.getNome());
        if (repo.findByNome(papel.getNome()).isPresent()) {
            return Optional.empty();
        }
        return Optional.of(repo.save(papel));
    }
}

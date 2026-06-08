package com.poo3.authserver.papeis;

import com.poo3.authserver.erros.ConflictException;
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

    public Papel inserir(Papel papel) {
        papel.setNome(papel.getNome());
        if (repo.findByNome(papel.getNome()).isPresent()) {
            throw new ConflictException("Papel %s já existe".formatted(papel.getNome()));
        }
        return repo.save(papel);
    }
}

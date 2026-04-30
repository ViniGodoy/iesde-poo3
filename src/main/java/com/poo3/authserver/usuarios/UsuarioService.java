package com.poo3.authserver.usuarios;

import com.poo3.authserver.papeis.PapelRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Service
public class UsuarioService {
    private final UsuarioRepository repo;
    private final PapelRepository papelRepo;

    public Optional<Usuario> inserir(Usuario usuario) {
        if (repo.existsByEmail(usuario.getEmail())) {
            return Optional.empty();
        }
        return Optional.of(repo.save(usuario));
    }

    public List<Usuario> listar(String campo, boolean asc) {
        campo = campo == null || campo.equalsIgnoreCase("id") ? "id" : "nome";
        final var ordem = asc ?
            Sort.by(campo).ascending() : Sort.by(campo).descending();
        return repo.findAll(ordem);
    }

    public Optional<Usuario> buscarPorId(Long id) {
        return repo.findById(id);
    }

    public boolean excluirPorId(Long id) {
        if (!repo.existsById(id)) {
            return false;
        }
        repo.deleteById(id);
        return true;
    }

    @Transactional
    public Optional<Boolean> atribuirPapel(long id, String nome) {
        //Busca o papel
        nome = nome.toUpperCase();
        final var papel = papelRepo.findByNome(nome).orElse(null);

        if (papel == null) return Optional.empty();

        //Busca o usuário
        final var usuario = repo.findById(id).orElse(null);

        if (usuario == null) return Optional.empty();

        //Testa se o usuário já possui o papel
        if (usuario.getPapeis().stream()
            .anyMatch(p -> p.getId().equals(papel.getId()))
        ) {
            return Optional.of(false);
        }

        //Associa o papel
        usuario.getPapeis().add(papel);
        repo.save(usuario);
        return Optional.of(true);
    }

    public List<Usuario> buscarPorPapel(String nome) {
        return repo.buscarPorPapel(nome);
    }
}

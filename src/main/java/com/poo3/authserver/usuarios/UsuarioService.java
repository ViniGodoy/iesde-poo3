package com.poo3.authserver.usuarios;

import com.poo3.authserver.erros.ConflictException;
import com.poo3.authserver.erros.NotFoundException;
import com.poo3.authserver.erros.UnauthorizedException;
import com.poo3.authserver.papeis.PapelRepository;
import com.poo3.authserver.security.Jwt;
import com.poo3.authserver.usuarios.responses.LoginResponse;
import com.poo3.authserver.usuarios.responses.UsuarioResponse;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Service
@Slf4j
public class UsuarioService {
    private final UsuarioRepository repo;
    private final PapelRepository papelRepo;
    private final Jwt jwt;

    public Usuario inserir(Usuario usuario) {
        if (repo.existsByEmail(usuario.getEmail())) {
            throw new ConflictException(
                "Usuário duplicado: %s".formatted(usuario.getEmail())
            );
        }
        return repo.save(usuario);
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
        log.warn("Usuário {} excluído", id);
        return true;
    }

    @Transactional
    public boolean atribuirPapel(long id, String nome) {
        //Busca o papel
        nome = nome.toUpperCase();
        final var papel = papelRepo.findByNome(nome).orElse(null);
        if (papel == null) throw new NotFoundException(
            "Papel %s não encontrado!".formatted(nome)
        );

        //Busca o usuário
        final var usuario = repo.findById(id).orElse(null);
        if (usuario == null) throw new NotFoundException(
            "Usuário %d não encontrado!".formatted(id)
        );

        //Testa se o usuário já possui o papel.
        // Dica: Podemos usar o contains já que agora o
        // equals e hashcode se baseiam somente no id.
        if (usuario.getPapeis().contains(papel)) {
            return false;
        }

        //Associa o papel
        usuario.getPapeis().add(papel);
        repo.save(usuario);
        return true;
    }

    public List<Usuario> buscarPorPapel(String nome) {
        return repo.buscarPorPapel(nome);
    }

    public LoginResponse login(String email, String senha) {
        final var usuario = repo.findByEmail(email).orElseThrow(
            () -> new UnauthorizedException("E-mail inválido!")
        );

        if (!usuario.getSenha().equals(senha))
            throw new UnauthorizedException("Senha inválida!");

        log.info("Usuário {} fez o login", usuario.getId());
        return new LoginResponse(
            jwt.createToken(usuario),
            new UsuarioResponse(usuario)
        );
    }

}

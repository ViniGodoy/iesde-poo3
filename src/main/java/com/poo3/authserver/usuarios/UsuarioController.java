package com.poo3.authserver.usuarios;

import com.poo3.authserver.erros.ForbiddenException;
import com.poo3.authserver.security.UsuarioToken;
import com.poo3.authserver.usuarios.requests.LoginRequest;
import com.poo3.authserver.usuarios.requests.UsuarioRequest;
import com.poo3.authserver.usuarios.responses.LoginResponse;
import com.poo3.authserver.usuarios.responses.UsuarioResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@RestController
@RequestMapping("/usuarios")
@Validated
public class UsuarioController {
    private final UsuarioService service;

    @PostMapping()
    public ResponseEntity<UsuarioResponse> inserir(
        @Valid @RequestBody UsuarioRequest usuario
    ) {
        final var inserido = service.inserir(usuario.toUsuario());
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(new UsuarioResponse(inserido));
    }

    @GetMapping()
    public ResponseEntity<List<UsuarioResponse>> listar(
        @Pattern(regexp = "id|nome") @RequestParam Optional<String> campo,
        @Pattern(regexp = "asc|desc") @RequestParam Optional<String> direcao
    ) {
        //Ajusta os parâmetros
        final var campoStr = campo.map(String::toLowerCase).orElse("nome");
        final var dirStr = direcao.map(String::toLowerCase).orElse("asc");

        //Validação. Recusa um campo inválido
        if (!campoStr.equals("id") && !campoStr.equals("nome")) {
            return ResponseEntity.badRequest().build();
        }
        //Converte direções inválidas para ascendente
        final var asc = !dirStr.equals("desc");
        final var usuarios = service
            .listar(campoStr, asc).stream()
            .map(UsuarioResponse::new)
            .toList();
        return ResponseEntity.ok(usuarios);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponse> buscarPorId(
        @Positive @PathVariable Long id
    ) {
        return service.buscarPorId(id)
            .map(UsuarioResponse::new)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "jwt")
    public ResponseEntity<Void> excluirPorId(
        @Positive @PathVariable Long id,
        Authentication auth
    ) {
        final var usuario = (UsuarioToken) auth.getPrincipal();
        if (!usuario.isAdmin() && !usuario.id().equals(id)) {
            throw new ForbiddenException("Sem permissão para excluir");
        }
        return service.excluirPorId(id) ?
            ResponseEntity.ok().build() :
            ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}/papeis/{papel}")
    @SecurityRequirement(name = "jwt")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> atribuirPapel(
        @Positive @PathVariable Long id,
        @PathVariable String papel
    ) {
        return service.atribuirPapel(id, papel) ?
            ResponseEntity.ok().build() :
            ResponseEntity.noContent().build();
    }

    @GetMapping("/papeis/{papel}")
    public List<UsuarioResponse> listarPorPapel(
        @PathVariable String papel
    ) {
        return service
            .buscarPorPapel(papel).stream()
            .map(UsuarioResponse::new)
            .toList();
    }

    @PostMapping("/login")
    public LoginResponse login(
        @Valid @RequestBody LoginRequest login
    ) {
        return service.login(login.email(), login.senha());
    }
}
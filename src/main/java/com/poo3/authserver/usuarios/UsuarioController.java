package com.poo3.authserver.usuarios;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@RestController
@RequestMapping("/usuarios")
public class UsuarioController {
    private final UsuarioService service;

    @PostMapping()
    public ResponseEntity<Usuario> inserir(
        @RequestBody Usuario usuario
    ) {
        return service.inserir(usuario)
            .map(u -> ResponseEntity
                .status(HttpStatus.CREATED)
                .body(u)
            ).orElse(ResponseEntity.badRequest().build());
    }

    @GetMapping()
    public ResponseEntity<List<Usuario>> listar(
        @RequestParam Optional<String> campo,
        @RequestParam Optional<String> direcao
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
        return ResponseEntity.ok(service.listar(campoStr, asc));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Usuario> buscarPorId(
        @PathVariable Long id
    ) {
        return service.buscarPorId(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluirPorId(
        @PathVariable Long id
    ) {
        return service.excluirPorId(id) ?
            ResponseEntity.ok().build() :
            ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}/papeis/{papel}")
    public ResponseEntity<Void> atribuirPapel(
        @PathVariable Long id,
        @PathVariable String papel
    ) {
        return service.atribuirPapel(id, papel)
            .map(r -> r ?
                ResponseEntity.ok() : ResponseEntity.noContent()
            ).orElse(ResponseEntity.notFound())
            .build();
    }

    @GetMapping("/papeis/{papel}")
    public List<Usuario> listarPorPapel(
        @PathVariable String papel
    ) {
        return service.buscarPorPapel(papel);
    }
}
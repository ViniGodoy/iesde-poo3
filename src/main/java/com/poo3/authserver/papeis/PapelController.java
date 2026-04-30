package com.poo3.authserver.papeis;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/papeis")
@RequiredArgsConstructor
public class PapelController {
    private final PapelService service;

    @GetMapping
    List<Papel> listar() {
        return service.listar();
    }

    @GetMapping("/{nome}")
    ResponseEntity<Papel> buscarPorNome(
        @PathVariable String nome
    ) {
        return service.buscarPorNome(nome)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    ResponseEntity<Papel> inserir(
        @RequestBody Papel papel
    ) {
        return service.inserir(papel)
            .map(p -> ResponseEntity
                .status(HttpStatus.CREATED)
                .body(p)
            ).orElse(ResponseEntity.badRequest().build());
    }
}

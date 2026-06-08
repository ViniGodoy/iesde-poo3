package com.poo3.authserver.papeis;

import com.poo3.authserver.papeis.requests.PapelRequest;
import com.poo3.authserver.papeis.responses.PapelResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/papeis")
@RequiredArgsConstructor
@SecurityRequirement(name = "jwt")
@PreAuthorize("hasRole('ADMIN')")
public class PapelController {
    private final PapelService service;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    List<Papel> listar() {
        return service.listar();
    }

    @GetMapping("/{nome}")
    ResponseEntity<PapelResponse> buscarPorNome(
        @PathVariable String nome
    ) {
        return service.buscarPorNome(nome)
            .map(PapelResponse::new)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    ResponseEntity<PapelResponse> inserir(
        @Valid @RequestBody PapelRequest papel
    ) {
        final var inserido = service.inserir(papel.toPapel());
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(new PapelResponse(inserido));
    }
}
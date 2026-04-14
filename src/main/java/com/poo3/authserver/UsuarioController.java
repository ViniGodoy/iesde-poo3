package com.poo3.authserver;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class UsuarioController {
    @GetMapping("/usuarios")
    public List<Usuario> listar() {
        return List.of(
                new Usuario("Vinicius", 46),
                new Usuario("Mariana", 17),
                new Usuario("Renata", 6)
        );
    }
}

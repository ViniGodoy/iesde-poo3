package com.poo3.authserver;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class RootController {
    @GetMapping("/ping")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }
}

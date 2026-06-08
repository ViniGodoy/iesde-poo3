package com.poo3.authserver.erros;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.servlet.http.HttpServletRequest;

import java.time.Instant;
import java.util.Collections;
import java.util.Map;

public record ErroResponse(
    String caminho,
    Instant data,
    String mensagem,
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    Map<String, String> detalhes
) {
    private static String formatarCaminho(HttpServletRequest request) {
        var verbo = request.getMethod();
        var uri = request.getRequestURI();
        var queryString = request.getQueryString();

        return (queryString != null)
            ? "%s %s?%s".formatted(verbo, uri, queryString)
            : "%s %s".formatted(verbo, uri);
    }

    public ErroResponse(HttpServletRequest request, String mensagem, Map<String, String> detalhes) {
        this(
            formatarCaminho(request), Instant.now(),
            mensagem, detalhes
        );
    }

    public ErroResponse(HttpServletRequest request, String mensagem) {
        this(formatarCaminho(request), Instant.now(),
            mensagem, Collections.emptyMap()
        );
    }
}
package com.poo3.authserver.security;

import com.poo3.authserver.usuarios.Usuario;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.jackson.io.JacksonDeserializer;
import io.jsonwebtoken.jackson.io.JacksonSerializer;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.Map;
import java.util.Optional;

import static org.springframework.http.HttpHeaders.AUTHORIZATION;

@Component
@Slf4j
public class Jwt {
    private static final String SECRET =
            "livro-programacao-orientada-a-objetos-3";
    private static final Long HORAS = 48L;
    private static final Long HORAS_ADMIN = 4L;
    private static final String ISSUER = "AuthServer";
    private static final String CAMPO = "usuario";

    public String createToken(Usuario usuario) {
        final var dto = new UsuarioToken(usuario);
        final var iat = ZonedDateTime.now(ZoneOffset.UTC);
        final var exp = iat.plusHours(
                dto.isAdmin() ? HORAS_ADMIN : HORAS
        );
        return Jwts.builder().json(new JacksonSerializer<>())
                .signWith(Keys.hmacShaKeyFor(SECRET.getBytes()))
                .issuedAt(Date.from(iat.toInstant()))
                .expiration(Date.from(exp.toInstant()))
                .issuer(ISSUER)
                .subject(usuario.getId().toString())
                .claim(CAMPO, dto)
                .compact();
    }

    public Optional<Authentication> extract(HttpServletRequest req) {
        try {
            final var header = req.getHeader(AUTHORIZATION);
            if (header == null || !header.startsWith("Bearer")) {
                return Optional.empty();
            }
            final var token = header.substring(7);
            final var claims = Jwts.parser()
                    .json(new JacksonDeserializer<>(
                            Map.of(CAMPO, UsuarioToken.class)
                    ))
                    .verifyWith(Keys.hmacShaKeyFor(SECRET.getBytes()))
                    .build()
                    .parseSignedClaims(token).getPayload();

            final var dto = claims.get(CAMPO, UsuarioToken.class);
            final var authorities = dto.papeis().stream()
                    .map(p -> new SimpleGrantedAuthority("ROLE_" + p))
                    .toList();

            return Optional.of(UsernamePasswordAuthenticationToken
                    .authenticated(this, dto.id(), authorities)
            );
        } catch (Throwable e) {
            log.debug("Token rejeitado.", e);
            return Optional.empty();
        }
    }
}
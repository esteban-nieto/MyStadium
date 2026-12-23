package com.MyStadium.Auth.infrastructure.adapter.output.jwt;

import com.MyStadium.Auth.domain.entity.Usuario;
import com.MyStadium.Auth.domain.gateway.TokenGateway;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

@Component
public class JwtTokenGatewayImpl implements TokenGateway {
    private final SecretKey clave;
    private final Duration vigencia;

    public JwtTokenGatewayImpl(@Value("${jwt.secret}") String secreto,
                               @Value("${jwt.vigencia-minutos:60}") long minutos) {
        byte[] bytes = secreto.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalStateException("JWT_SECRET debe tener al menos 32 caracteres");
        }
        this.clave = Keys.hmacShaKeyFor(bytes);
        this.vigencia = Duration.ofMinutes(minutos);
    }

    @Override
    public String generar(Usuario usuario) {
        Instant ahora = Instant.now();
        return Jwts.builder()
                .subject(usuario.getId())
                .claim("rol", usuario.getRol())
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(ahora.plus(vigencia)))
                .signWith(clave)
                .compact();
    }
}

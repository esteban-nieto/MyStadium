package com.MyStadium.Auth.infrastructure.adapter.output.jwt;

import com.MyStadium.Auth.domain.entity.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenGatewayImplTest {
    private static final String SECRETO = "clave-de-pruebas-con-mas-de-32-caracteres";

    @Test
    void generar_FirmaConSujetoYRol() {
        JwtTokenGatewayImpl gateway = new JwtTokenGatewayImpl(SECRETO, 60);
        String token = gateway.generar(Usuario.builder().id("7").rol("USER").build());

        Claims claims = Jwts.parser()
                .verifyWith(Keys.hmacShaKeyFor(SECRETO.getBytes(StandardCharsets.UTF_8)))
                .build()
                .parseSignedClaims(token)
                .getPayload();
        assertEquals("7", claims.getSubject());
        assertEquals("USER", claims.get("rol"));
        assertTrue(claims.getExpiration().after(claims.getIssuedAt()));
    }

    @Test
    void secretoCorto_NoArranca() {
        assertThrows(IllegalStateException.class, () -> new JwtTokenGatewayImpl("corta", 60));
    }
}

package com.MyStadium.Auth.infrastructure.adapter.output.jwt;

import com.MyStadium.Auth.domain.entity.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenGatewayImplTest {
    private static final String SECRETO = "clave-de-pruebas-con-mas-de-32-caracteres";
    private static final String EMISOR = "mystadium-auth";

    private Claims leer(String token, String secreto) {
        return Jwts.parser()
                .verifyWith(Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8)))
                .requireIssuer(EMISOR)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    @Test
    void generar_FirmaConSujetoYRol() {
        JwtTokenGatewayImpl gateway = new JwtTokenGatewayImpl(SECRETO, 60, EMISOR);
        String token = gateway.generar(Usuario.builder().id("7").rol("USER").build());

        Claims claims = leer(token, SECRETO);
        assertEquals(EMISOR, claims.getIssuer());
        assertEquals("7", claims.getSubject());
        assertEquals("USER", claims.get("rol"));
        assertTrue(claims.getExpiration().after(claims.getIssuedAt()));
    }

    @Test
    void secretoCorto_NoArranca() {
        assertThrows(IllegalStateException.class, () -> new JwtTokenGatewayImpl("corta", 60, EMISOR));
    }

    @Test
    void vigenciaNoPositiva_NoArranca() {
        assertThrows(IllegalStateException.class, () -> new JwtTokenGatewayImpl(SECRETO, 0, EMISOR));
        assertThrows(IllegalStateException.class, () -> new JwtTokenGatewayImpl(SECRETO, -5, EMISOR));
    }

    @Test
    void generar_ExpiraSegunLaVigencia() {
        String token = new JwtTokenGatewayImpl(SECRETO, 15, EMISOR).generar(Usuario.builder().id("7").rol("USER").build());
        Claims claims = leer(token, SECRETO);
        long minutos = (claims.getExpiration().getTime() - claims.getIssuedAt().getTime()) / 60_000;
        assertEquals(15, minutos);
    }

    @Test
    void tokenFirmadoConOtraClave_EsRechazado() {
        String token = new JwtTokenGatewayImpl(SECRETO, 60, EMISOR).generar(Usuario.builder().id("7").rol("USER").build());
        assertThrows(JwtException.class, () -> leer(token, "otra-clave-distinta-con-mas-de-32-caracteres"));
    }
}

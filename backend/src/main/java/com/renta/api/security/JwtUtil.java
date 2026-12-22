package com.renta.api.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {

    private final SecretKey llaveFirma;
    private final long expiracionMs;

    public JwtUtil(
            @Value("${app.jwt.secret:claveSecretaSuperSeguraParaSistemaRentaVehiculos2026Min32Chars}") String secreto,
            @Value("${app.jwt.expiration-ms:86400000}") long expiracionMs) {
        byte[] bytes = secreto.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            byte[] padded = new byte[32];
            System.arraycopy(bytes, 0, padded, 0, bytes.length);
            bytes = padded;
        }
        this.llaveFirma = Keys.hmacShaKeyFor(bytes);
        this.expiracionMs = expiracionMs;
    }

    public String generarToken(String numeroEmpleado, String rol) {
        Date ahora = new Date();
        Date expiracion = new Date(ahora.getTime() + expiracionMs);

        return Jwts.builder()
                .subject(numeroEmpleado)
                .claim("role", rol)
                .issuedAt(ahora)
                .expiration(expiracion)
                .signWith(llaveFirma)
                .compact();
    }

    public Claims extraerClaims(String token) {
        return Jwts.parser()
                .verifyWith(llaveFirma)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String obtenerNumeroEmpleado(String token) {
        return extraerClaims(token).getSubject();
    }

    public String obtenerRol(String token) {
        Object rol = extraerClaims(token).get("role");
        return rol != null ? rol.toString() : null;
    }

    public boolean esTokenValido(String token) {
        try {
            Claims claims = extraerClaims(token);
            return claims.getExpiration() != null && claims.getExpiration().after(new Date());
        } catch (Exception ex) {
            return false;
        }
    }
}
package pe.edu.utp.alivio.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

public class JwtUtil {
    private final SecretKey signingKey;
    private final long expirationMs;

    public JwtUtil(@Value("${alivio.jwt.secret:alivio-desarrollo-cambiar-para-produccion-2026}") String secret,
                   @Value("${alivio.jwt.expiration-ms:2592000000}") long expirationMs) {
        if (secret.length() < 32) {
            throw new IllegalStateException("alivio.jwt.secret debe tener al menos 32 caracteres");
        }
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
    }

    public long getExpirationMs() {
        return expirationMs;
    }

    public String generarToken(String username, String rol) {
        Date ahora = new Date();
        return Jwts.builder()
            .subject(username)
            .claim("rol", rol)
            .issuedAt(ahora)
            .expiration(new Date(ahora.getTime() + expirationMs))
            .signWith(signingKey)
            .compact();
    }

    public Claims obtenerClaims(String token) {
        return Jwts.parser().verifyWith(signingKey).build().parseSignedClaims(token).getPayload();
    }

    public boolean esValido(String token, String username) {
        try {
            Claims claims = obtenerClaims(token);
            return username.equals(claims.getSubject())
                && claims.getExpiration().after(new Date());
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
}

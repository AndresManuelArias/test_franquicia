package com.company.franchise.application.service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;

@Service
public class JwtService {

    @Value("${jwt.secret.key}")
    private String secretKey;

    @Value("${jwt.expiration.ms}")
    private long expirationTime;

    @PostConstruct
    public void init() {

        if (secretKey.length() < 32) {
            throw new IllegalArgumentException(
                "JWT secret key must be at least 32 characters long for HS256 algorithm");
        }
    }

    /**
     * Genera un JWT token con los claims proporcionados
     * 
     * @param subject Subject del token (generalmente el username o user id)
     * @param claims Claims adicionales a incluir en el token
     * @return Token JWT generado
     */
    public String generateToken(String subject, Map<String, Object> claims) {
        if (claims == null) {
            claims = new HashMap<>();
        }

        Date now = new Date();
        Date expirationDate = new Date(now.getTime() + expirationTime);

        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuedAt(now)
                .expiration(expirationDate)
                .signWith(Keys.hmacShaKeyFor(secretKey.getBytes()),
                        SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Genera un JWT token simple sin claims adicionales
     * 
     * @param subject Subject del token
     * @return Token JWT generado
     */
    public String generateToken(String subject) {
        return generateToken(subject, new HashMap<>());
    }

    /**
     * Valida un JWT token y extrae los claims
     * 
     * @param token Token JWT a validar
     * @return Claims del token si es válido
     * @throws Exception si el token es inválido o está expirado
     */
    public Claims validateToken(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(Keys.hmacShaKeyFor(secretKey.getBytes()))
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid or expired JWT token: " + e.getMessage());
        }
    }

    /**
     * Extrae el subject (username/user id) del token
     * 
     * @param token Token JWT
     * @return Subject del token
     */
    public String getSubjectFromToken(String token) {
        return validateToken(token).getSubject();
    }

    /**
     * Verifica si el token está expirado
     * 
     * @param token Token JWT
     * @return true si el token está expirado, false en caso contrario
     */
    public boolean isTokenExpired(String token) {
        try {
            Claims claims = validateToken(token);
            return claims.getExpiration().before(new Date());
        } catch (Exception e) {
            return true;
        }
    }

    /**
     * Obtiene el tiempo de expiración configurado en milisegundos
     * 
     * @return Tiempo de expiración en ms
     */
    public long getExpirationTime() {
        return expirationTime;
    }
}

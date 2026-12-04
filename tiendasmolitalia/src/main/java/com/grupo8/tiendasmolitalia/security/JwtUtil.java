package com.grupo8.tiendasmolitalia.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Component
public class JwtUtil {

    // Clave secreta — cámbiala por una propia en producción
    @Value("${jwt.secret:miClaveSecretaMuySeguraParaMolitaliaStore1234567890}")
    private String secret;

    // Tiempo de validez: 24 horas en milisegundos
    @Value("${jwt.expiration:86400000}")
    private Long expiration;

    // Generar clave criptográfica
    private SecretKey getSigningKey() {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    // Extraer nombre de usuario del token
    public String extraerUsername(String token) {
        return extraerReclamo(token, Claims::getSubject);
    }

    // Extraer fecha de expiración
    public Date extraerExpiracion(String token) {
        return extraerReclamo(token, Claims::getExpiration);
    }

    // Método genérico para extraer cualquier dato del token
    private <T> T extraerReclamo(String token, Function<Claims, T> reclamoResolver) {
        final Claims reclamos = extraerTodosReclamos(token);
        return reclamoResolver.apply(reclamos);
    }

    // Leer todos los reclamos del token
    private Claims extraerTodosReclamos(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    // Verificar si el token expiró
    private boolean esTokenExpirado(String token) {
        return extraerExpiracion(token).before(new Date());
    }

    // Generar token para un usuario
    public String generarToken(UserDetails userDetails) {
        Map<String, Object> reclamos = new HashMap<>();
        return crearToken(reclamos, userDetails.getUsername());
    }

    // Generar token con roles incluidos
    public String generarTokenConRoles(UserDetails userDetails, String rol) {
        Map<String, Object> reclamos = new HashMap<>();
        reclamos.put("rol", rol);
        return crearToken(reclamos, userDetails.getUsername());
    }

    // Crear el token JWT
    private String crearToken(Map<String, Object> reclamos, String sujeto) {
        return Jwts.builder()
                .setClaims(reclamos)
                .setSubject(sujeto)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    // Validar token
    public boolean validarToken(String token, UserDetails userDetails) {
        final String usernameExtraido = extraerUsername(token);
        return (usernameExtraido.equals(userDetails.getUsername()) && !esTokenExpirado(token));
    }

    // Validar token solo por nombre de usuario
    public boolean validarTokenPorUsername(String token, String username) {
        final String usernameExtraido = extraerUsername(token);
        return (usernameExtraido.equals(username) && !esTokenExpirado(token));
    }
}
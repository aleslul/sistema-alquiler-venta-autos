package com.becerra.alquilerventa.seguridad;

import com.becerra.alquilerventa.modelo.Persona;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.io.IOException;
import java.io.InputStream;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Properties;
import java.util.UUID;
import javax.crypto.SecretKey;

public final class JwtUtil {
    private static final SecretKey CLAVE;
    private static final int MINUTOS;
    private static final String EMISOR;
    private static final boolean COOKIE_SEGURA;

    static {
        Properties cfg = new Properties();
        try (InputStream in = JwtUtil.class.getClassLoader().getResourceAsStream("jwt.properties")) {
            if (in == null) throw new IllegalStateException("No se encontró jwt.properties");
            cfg.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer jwt.properties", e);
        }

        String secreto = cfg.getProperty("jwt.secreto");
        CLAVE = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secreto.trim()));
        MINUTOS = Integer.parseInt(cfg.getProperty("jwt.minutos", "60").trim());
        EMISOR = cfg.getProperty("jwt.emisor", "alquilerventa_autos").trim();
        COOKIE_SEGURA = Boolean.parseBoolean(cfg.getProperty("jwt.cookie.segura", "false").trim());
    }

    private JwtUtil() { }

    public static TokenGenerado generar(Persona p) {
        String jti = UUID.randomUUID().toString();
        Instant emision = Instant.now();
        Instant expiracion = emision.plus(MINUTOS, ChronoUnit.MINUTES);

        String token = Jwts.builder()
                .id(jti)
                .issuer(EMISOR)
                .subject(p.getCorreo())
                .claim("uid", p.getPersonaId())
                .claim("nombre", p.getNombreCompleto())
                .claim("rol", p.getTipoRegistro()) 
                .issuedAt(Date.from(emision))
                .expiration(Date.from(expiracion))
                .signWith(CLAVE, Jwts.SIG.HS256)
                .compact();

        return new TokenGenerado(token, jti, emision, expiracion);
    }

    public static UsuarioSesion validar(String token) {
        Claims c = Jwts.parser()
                .verifyWith(CLAVE)
                .requireIssuer(EMISOR)
                .clockSkewSeconds(30)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return aUsuarioSesion(c);
    }

    private static UsuarioSesion aUsuarioSesion(Claims c) {
        return new UsuarioSesion(
                c.get("uid", Integer.class),
                c.getSubject(),
                c.get("nombre", String.class),
                c.get("rol", String.class),
                c.getId(),
                c.getExpiration()
        );
    }

    public static int getMinutos() { return MINUTOS; }
    public static boolean isCookieSegura() { return COOKIE_SEGURA; }

    public record TokenGenerado(String token, String jti, Instant emision, Instant expiracion) { }
}

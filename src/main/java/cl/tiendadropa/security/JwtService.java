package cl.tiendadropa.security;

import cl.tiendadropa.exception.TokenInvalidoException;
import cl.tiendadropa.model.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Genera y valida los tokens JWT.
 * - access token: dura pocos minutos, se manda en cada request (Authorization: Bearer ...).
 * - refresh token: dura días, solo sirve para pedir un access token nuevo (renovación).
 * Ambos van firmados con HMAC-SHA256 usando un secreto que viene de la configuración.
 */
@Service
public class JwtService {

    public static final String TIPO_ACCESS = "access";
    public static final String TIPO_REFRESH = "refresh";

    private final SecretKey clave;
    private final long accessMs;
    private final long refreshMs;

    public JwtService(@Value("${app.jwt.secret}") String secreto,
                      @Value("${app.jwt.access-minutes}") long accessMinutos,
                      @Value("${app.jwt.refresh-days}") long refreshDias) {
        this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
        this.accessMs = accessMinutos * 60_000L;
        this.refreshMs = refreshDias * 24L * 60 * 60_000L;
    }

    public String generarAccessToken(Usuario u) { return generar(u, TIPO_ACCESS, accessMs); }

    public String generarRefreshToken(Usuario u) { return generar(u, TIPO_REFRESH, refreshMs); }

    private String generar(Usuario u, String tipo, long duracionMs) {
        long ahora = System.currentTimeMillis();
        return Jwts.builder()
                .subject(u.getEmail())
                .claim("rol", u.getRol().name())
                .claim("tipo", tipo)
                .issuedAt(new Date(ahora))
                .expiration(new Date(ahora + duracionMs))
                .signWith(clave)
                .compact();
    }

    /** Verifica firma y expiración. Lanza TokenInvalidoException si algo falla. */
    public Claims leer(String token) {
        try {
            return Jwts.parser().verifyWith(clave).build().parseSignedClaims(token).getPayload();
        } catch (JwtException | IllegalArgumentException e) {
            throw new TokenInvalidoException("Token inválido o expirado");
        }
    }

    /** Lee el token y exige que sea del tipo esperado (así un refresh no sirve como access). */
    public Claims leerDeTipo(String token, String tipoEsperado) {
        Claims claims = leer(token);
        if (!tipoEsperado.equals(claims.get("tipo", String.class))) {
            throw new TokenInvalidoException("Tipo de token incorrecto");
        }
        return claims;
    }
}

package cl.tiendadropa;

import cl.tiendadropa.exception.TokenInvalidoException;
import cl.tiendadropa.model.Rol;
import cl.tiendadropa.model.Usuario;
import cl.tiendadropa.security.JwtService;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private final JwtService jwt = new JwtService("secreto-de-pruebas-de-al-menos-32-caracteres-ok", 30, 7);

    private Usuario usuario(Rol rol) {
        Usuario u = new Usuario();
        u.setEmail("alguien@tienda.cl");
        u.setRol(rol);
        return u;
    }

    @Test
    void accessTokenGuardaEmailYRol() {
        String token = jwt.generarAccessToken(usuario(Rol.VENDEDOR));
        Claims c = jwt.leerDeTipo(token, JwtService.TIPO_ACCESS);
        assertEquals("alguien@tienda.cl", c.getSubject());
        assertEquals("VENDEDOR", c.get("rol", String.class));
    }

    @Test
    void refreshTokenNoSirveComoAccessToken() {
        String refresh = jwt.generarRefreshToken(usuario(Rol.CLIENTE));
        assertThrows(TokenInvalidoException.class, () -> jwt.leerDeTipo(refresh, JwtService.TIPO_ACCESS));
    }

    @Test
    void tokenAlteradoSeRechaza() {
        String token = jwt.generarAccessToken(usuario(Rol.ADMIN));
        String roto = token.substring(0, token.length() - 2) + "xx";
        assertThrows(TokenInvalidoException.class, () -> jwt.leer(roto));
    }

    @Test
    void tokenFirmadoConOtroSecretoSeRechaza() {
        JwtService otro = new JwtService("otro-secreto-completamente-distinto-de-32-chars!!", 30, 7);
        String token = otro.generarAccessToken(usuario(Rol.ADMIN));
        assertThrows(TokenInvalidoException.class, () -> jwt.leer(token));
    }

    @Test
    void tokenExpiradoSeRechaza() {
        JwtService corto = new JwtService("secreto-de-pruebas-de-al-menos-32-caracteres-ok", -1, 7);
        String token = corto.generarAccessToken(usuario(Rol.CLIENTE));
        assertThrows(TokenInvalidoException.class, () -> jwt.leer(token));
    }
}

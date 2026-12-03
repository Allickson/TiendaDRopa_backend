package cl.tiendadropa.service;

import cl.tiendadropa.dto.*;
import cl.tiendadropa.exception.ReglaNegocioException;
import cl.tiendadropa.exception.TokenInvalidoException;
import cl.tiendadropa.model.Rol;
import cl.tiendadropa.model.Usuario;
import cl.tiendadropa.repository.UsuarioRepository;
import cl.tiendadropa.security.JwtService;
import io.jsonwebtoken.Claims;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UsuarioRepository usuarios, PasswordEncoder encoder, JwtService jwt) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        Usuario u = usuarios.findByEmailIgnoreCase(req.email())
                .orElseThrow(() -> new TokenInvalidoException("Email o contraseña incorrectos"));
        if (!encoder.matches(req.password(), u.getPassword())) {
            throw new TokenInvalidoException("Email o contraseña incorrectos");
        }
        return respuesta(u);
    }

    /** El registro público siempre crea un CLIENTE; el rol no lo elige quien se registra. */
    @Transactional
    public AuthResponse registrar(RegistroRequest req) {
        if (!RunUtil.esValido(req.run())) throw new ReglaNegocioException("El RUN no es válido");
        if (usuarios.existsByEmailIgnoreCase(req.email())) throw new ReglaNegocioException("Ese email ya está registrado");
        String run = RunUtil.normalizar(req.run());
        if (usuarios.existsByRun(run)) throw new ReglaNegocioException("Ese RUN ya está registrado");

        Usuario u = new Usuario();
        u.setRun(run);
        u.setNombre(req.nombre());
        u.setApellidos(req.apellidos());
        u.setEmail(req.email().toLowerCase());
        u.setPassword(encoder.encode(req.password()));
        u.setRol(Rol.CLIENTE);
        u.setRegion(req.region());
        u.setComuna(req.comuna());
        u.setDireccion(req.direccion());
        return respuesta(usuarios.save(u));
    }

    /** Renovación: con un refresh token válido se entrega un par de tokens nuevo. */
    @Transactional(readOnly = true)
    public AuthResponse renovar(RefreshRequest req) {
        Claims claims = jwt.leerDeTipo(req.refreshToken(), JwtService.TIPO_REFRESH);
        Usuario u = usuarios.findByEmailIgnoreCase(claims.getSubject())
                .orElseThrow(() -> new TokenInvalidoException("El usuario ya no existe"));
        return respuesta(u);
    }

    @Transactional(readOnly = true)
    public UsuarioResponse perfil(String email) {
        return usuarios.findByEmailIgnoreCase(email)
                .map(UsuarioResponse::de)
                .orElseThrow(() -> new TokenInvalidoException("El usuario ya no existe"));
    }

    private AuthResponse respuesta(Usuario u) {
        return new AuthResponse(jwt.generarAccessToken(u), jwt.generarRefreshToken(u), UsuarioResponse.de(u));
    }
}

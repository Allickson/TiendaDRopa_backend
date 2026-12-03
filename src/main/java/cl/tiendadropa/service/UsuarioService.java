package cl.tiendadropa.service;

import cl.tiendadropa.dto.UsuarioRequest;
import cl.tiendadropa.dto.UsuarioResponse;
import cl.tiendadropa.exception.RecursoNoEncontradoException;
import cl.tiendadropa.exception.ReglaNegocioException;
import cl.tiendadropa.model.Rol;
import cl.tiendadropa.model.Usuario;
import cl.tiendadropa.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Gestión de usuarios por el administrador (puede asignar cualquier rol). */
@Service
public class UsuarioService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;

    public UsuarioService(UsuarioRepository usuarios, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.encoder = encoder;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() { return usuarios.findAll().stream().map(UsuarioResponse::de).toList(); }

    @Transactional(readOnly = true)
    public UsuarioResponse obtener(Long id) { return UsuarioResponse.de(buscar(id)); }

    @Transactional
    public UsuarioResponse crear(UsuarioRequest req) {
        if (req.password() == null || req.password().isBlank()) throw new ReglaNegocioException("La contraseña es obligatoria");
        if (!RunUtil.esValido(req.run())) throw new ReglaNegocioException("El RUN no es válido");
        if (usuarios.existsByEmailIgnoreCase(req.email())) throw new ReglaNegocioException("Ese email ya está registrado");
        if (usuarios.existsByRun(RunUtil.normalizar(req.run()))) throw new ReglaNegocioException("Ese RUN ya está registrado");
        Usuario u = new Usuario();
        aplicar(u, req);
        u.setPassword(encoder.encode(req.password()));
        return UsuarioResponse.de(usuarios.save(u));
    }

    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioRequest req) {
        Usuario u = buscar(id);
        if (!RunUtil.esValido(req.run())) throw new ReglaNegocioException("El RUN no es válido");
        usuarios.findByEmailIgnoreCase(req.email()).ifPresent(otro -> {
            if (!otro.getId().equals(id)) throw new ReglaNegocioException("Ese email ya está registrado");
        });
        aplicar(u, req);
        if (req.password() != null && !req.password().isBlank()) u.setPassword(encoder.encode(req.password()));
        return UsuarioResponse.de(usuarios.save(u));
    }

    @Transactional
    public void eliminar(Long id) {
        buscar(id);
        usuarios.deleteById(id);
    }

    private void aplicar(Usuario u, UsuarioRequest req) {
        Rol rol;
        try {
            rol = Rol.valueOf(req.rol().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ReglaNegocioException("Rol inválido (use ADMIN, VENDEDOR o CLIENTE)");
        }
        u.setRun(RunUtil.normalizar(req.run()));
        u.setNombre(req.nombre());
        u.setApellidos(req.apellidos());
        u.setEmail(req.email().toLowerCase());
        u.setRol(rol);
        u.setRegion(req.region());
        u.setComuna(req.comuna());
        u.setDireccion(req.direccion());
    }

    private Usuario buscar(Long id) {
        return usuarios.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Usuario " + id + " no existe"));
    }
}

package cl.tiendadropa.dto;

import cl.tiendadropa.model.Usuario;

public record UsuarioResponse(Long id, String run, String nombre, String apellidos, String email,
                              String rol, String region, String comuna, String direccion) {
    public static UsuarioResponse de(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getRun(), u.getNombre(), u.getApellidos(), u.getEmail(),
                u.getRol().name(), u.getRegion(), u.getComuna(), u.getDireccion());
    }
}

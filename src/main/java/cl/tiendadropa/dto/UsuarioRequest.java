package cl.tiendadropa.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Usado por el administrador para crear/editar usuarios (incluye el rol). Si password va vacío al editar, no se cambia. */
public record UsuarioRequest(
        @NotBlank(message = "El RUN es obligatorio") String run,
        @NotBlank(message = "El nombre es obligatorio") String nombre,
        @NotBlank(message = "Los apellidos son obligatorios") String apellidos,
        @NotBlank(message = "El email es obligatorio") @Email(message = "Email inválido") String email,
        String password,
        @NotNull(message = "El rol es obligatorio") String rol,
        String region, String comuna, String direccion) {}

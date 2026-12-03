package cl.tiendadropa.dto;

public record AuthResponse(String accessToken, String refreshToken, UsuarioResponse usuario) {}

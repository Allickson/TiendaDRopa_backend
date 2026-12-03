package cl.tiendadropa.controller;

import cl.tiendadropa.dto.*;
import cl.tiendadropa.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticación", description = "Login, registro, renovación de token y perfil")
public class AuthController {

    private final AuthService auth;

    public AuthController(AuthService auth) { this.auth = auth; }

    @Operation(summary = "Iniciar sesión (devuelve access y refresh token)")
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) { return auth.login(req); }

    @Operation(summary = "Registrar un cliente nuevo")
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse registrar(@Valid @RequestBody RegistroRequest req) { return auth.registrar(req); }

    @Operation(summary = "Renovar tokens con un refresh token válido")
    @PostMapping("/refresh")
    public AuthResponse renovar(@Valid @RequestBody RefreshRequest req) { return auth.renovar(req); }

    @Operation(summary = "Datos del usuario autenticado")
    @GetMapping("/me")
    public UsuarioResponse me(Authentication authentication) { return auth.perfil(authentication.getName()); }
}

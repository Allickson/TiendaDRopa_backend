package cl.tiendadropa.controller;

import cl.tiendadropa.dto.BoletaRequest;
import cl.tiendadropa.dto.BoletaResponse;
import cl.tiendadropa.dto.EstadoRequest;
import cl.tiendadropa.service.BoletaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/boletas")
@Tag(name = "Boletas (órdenes)", description = "Compras: el cliente compra; ADMIN y VENDEDOR ven; solo ADMIN modifica")
public class BoletaController {

    private final BoletaService servicio;

    public BoletaController(BoletaService servicio) { this.servicio = servicio; }

    @Operation(summary = "Crear una compra (usuario autenticado)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BoletaResponse crear(Authentication auth, @Valid @RequestBody BoletaRequest req) {
        return servicio.crear(auth.getName(), req);
    }

    @Operation(summary = "Listar todas las órdenes (ADMIN, VENDEDOR)")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','VENDEDOR')")
    public List<BoletaResponse> listar() { return servicio.listarTodas(); }

    @Operation(summary = "Mis compras (usuario autenticado)")
    @GetMapping("/mis-compras")
    public List<BoletaResponse> misCompras(Authentication auth) { return servicio.listarDe(auth.getName()); }

    @Operation(summary = "Detalle de una orden (personal: cualquiera; cliente: solo las suyas)")
    @GetMapping("/{id}")
    public BoletaResponse obtener(@PathVariable Long id, Authentication auth) {
        boolean personal = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_VENDEDOR"));
        return servicio.obtener(id, auth.getName(), personal);
    }

    @Operation(summary = "Cambiar estado de una orden (ADMIN)")
    @PutMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMIN')")
    public BoletaResponse estado(@PathVariable Long id, @Valid @RequestBody EstadoRequest req) {
        return servicio.cambiarEstado(id, req.estado());
    }

    @Operation(summary = "Eliminar una orden (ADMIN)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) { servicio.eliminar(id); }
}

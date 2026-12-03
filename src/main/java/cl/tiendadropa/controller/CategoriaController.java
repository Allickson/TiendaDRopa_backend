package cl.tiendadropa.controller;

import cl.tiendadropa.dto.CategoriaRequest;
import cl.tiendadropa.dto.CategoriaResponse;
import cl.tiendadropa.service.CategoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categorias")
@Tag(name = "Categorías", description = "Lectura pública; crear/editar/eliminar solo ADMIN")
public class CategoriaController {

    private final CategoriaService servicio;

    public CategoriaController(CategoriaService servicio) { this.servicio = servicio; }

    @Operation(summary = "Listar categorías")
    @GetMapping
    public List<CategoriaResponse> listar() { return servicio.listar(); }

    @Operation(summary = "Detalle de una categoría")
    @GetMapping("/{id}")
    public CategoriaResponse obtener(@PathVariable Long id) { return servicio.obtener(id); }

    @Operation(summary = "Crear categoría (ADMIN)")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public CategoriaResponse crear(@Valid @RequestBody CategoriaRequest req) { return servicio.crear(req); }

    @Operation(summary = "Actualizar categoría (ADMIN)")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public CategoriaResponse actualizar(@PathVariable Long id, @Valid @RequestBody CategoriaRequest req) {
        return servicio.actualizar(id, req);
    }

    @Operation(summary = "Eliminar categoría (ADMIN)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) { servicio.eliminar(id); }
}

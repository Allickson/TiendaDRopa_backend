package cl.tiendadropa.controller;

import cl.tiendadropa.dto.ProductoRequest;
import cl.tiendadropa.dto.ProductoResponse;
import cl.tiendadropa.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/productos")
@Tag(name = "Productos", description = "Lectura pública; crear/editar/eliminar solo ADMIN")
public class ProductoController {

    private final ProductoService servicio;

    public ProductoController(ProductoService servicio) { this.servicio = servicio; }

    @Operation(summary = "Listar productos (filtros opcionales: categoriaId, q)")
    @GetMapping
    public List<ProductoResponse> listar(@RequestParam(required = false) Long categoriaId,
                                         @RequestParam(required = false) String q) {
        return servicio.listar(categoriaId, q);
    }

    @Operation(summary = "Detalle de un producto")
    @GetMapping("/{id}")
    public ProductoResponse obtener(@PathVariable Long id) { return servicio.obtener(id); }

    @Operation(summary = "Crear producto (ADMIN)")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductoResponse crear(@Valid @RequestBody ProductoRequest req) { return servicio.crear(req); }

    @Operation(summary = "Actualizar producto (ADMIN)")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ProductoResponse actualizar(@PathVariable Long id, @Valid @RequestBody ProductoRequest req) {
        return servicio.actualizar(id, req);
    }

    @Operation(summary = "Eliminar producto (ADMIN)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) { servicio.eliminar(id); }
}

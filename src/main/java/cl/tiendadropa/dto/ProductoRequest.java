package cl.tiendadropa.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record ProductoRequest(
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 100) String nombre,
        @Size(max = 1000) String descripcion,
        @NotNull(message = "El precio es obligatorio") @Min(value = 0, message = "El precio no puede ser negativo") Integer precio,
        @Min(value = 0, message = "El precio de oferta no puede ser negativo") Integer precioOferta,
        @NotEmpty(message = "Debe indicar al menos una talla") List<@Valid TallaStock> tallas,
        String imagen,
        @NotNull(message = "La categoría es obligatoria") Long categoriaId) {}

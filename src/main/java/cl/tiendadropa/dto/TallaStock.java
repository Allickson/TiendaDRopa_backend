package cl.tiendadropa.dto;

import cl.tiendadropa.model.ProductoTalla;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Talla con su stock (se usa tanto al recibir como al responder). */
public record TallaStock(
        @NotBlank(message = "La talla es obligatoria") @Size(max = 10, message = "La talla es muy larga") String talla,
        @NotNull(message = "El stock de la talla es obligatorio") @Min(value = 0, message = "El stock no puede ser negativo") Integer stock) {

    public static TallaStock de(ProductoTalla t) { return new TallaStock(t.getTalla(), t.getStock()); }
}

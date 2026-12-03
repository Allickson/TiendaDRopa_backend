package cl.tiendadropa.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record BoletaRequest(
        @NotEmpty(message = "El carrito no puede estar vacío") List<@Valid Item> items,
        String direccion, String region, String comuna) {

    public record Item(
            @NotNull(message = "Falta el producto") Long productoId,
            @NotBlank(message = "Falta la talla") String talla,
            @NotNull(message = "Falta la cantidad") @Min(value = 1, message = "La cantidad mínima es 1") Integer cantidad) {}
}

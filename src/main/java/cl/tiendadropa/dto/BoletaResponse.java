package cl.tiendadropa.dto;

import cl.tiendadropa.model.Boleta;

import java.time.LocalDateTime;
import java.util.List;

public record BoletaResponse(Long id, String numeroOrden, LocalDateTime fecha, Integer total, String estado,
                             String direccionEnvio, String regionEnvio, String comunaEnvio,
                             Long usuarioId, String clienteNombre, String clienteEmail, List<Detalle> detalles) {

    public record Detalle(Long productoId, String producto, String talla, Integer cantidad, Integer precioUnitario, Integer subtotal) {}

    public static BoletaResponse de(Boleta b) {
        List<Detalle> det = b.getDetalles().stream()
                .map(d -> new Detalle(d.getProducto().getId(), d.getProducto().getNombre(),
                        d.getTalla(), d.getCantidad(), d.getPrecioUnitario(), d.getSubtotal()))
                .toList();
        return new BoletaResponse(b.getId(), b.getNumeroOrden(), b.getFecha(), b.getTotal(), b.getEstado(),
                b.getDireccionEnvio(), b.getRegionEnvio(), b.getComunaEnvio(),
                b.getUsuario().getId(), b.getUsuario().getNombre() + " " + b.getUsuario().getApellidos(),
                b.getUsuario().getEmail(), det);
    }
}

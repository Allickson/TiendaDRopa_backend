package cl.tiendadropa.dto;

import cl.tiendadropa.model.Producto;

import java.util.List;

/** "stock" es el total (suma de las tallas); "tallas" trae el detalle por talla. */
public record ProductoResponse(Long id, String nombre, String descripcion, Integer precio, Integer precioOferta,
                               Integer stock, List<TallaStock> tallas, String imagen, Long categoriaId, String categoriaNombre) {
    public static ProductoResponse de(Producto p) {
        return new ProductoResponse(p.getId(), p.getNombre(), p.getDescripcion(), p.getPrecio(), p.getPrecioOferta(),
                p.getStock(), p.getTallas().stream().map(TallaStock::de).toList(),
                p.getImagen(), p.getCategoria().getId(), p.getCategoria().getNombre());
    }
}

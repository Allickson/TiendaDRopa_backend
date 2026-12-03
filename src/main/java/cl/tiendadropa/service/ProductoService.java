package cl.tiendadropa.service;

import cl.tiendadropa.dto.ProductoRequest;
import cl.tiendadropa.dto.ProductoResponse;
import cl.tiendadropa.dto.TallaStock;
import cl.tiendadropa.exception.RecursoNoEncontradoException;
import cl.tiendadropa.exception.ReglaNegocioException;
import cl.tiendadropa.model.Categoria;
import cl.tiendadropa.model.Producto;
import cl.tiendadropa.model.ProductoTalla;
import cl.tiendadropa.repository.CategoriaRepository;
import cl.tiendadropa.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class ProductoService {

    private final ProductoRepository productos;
    private final CategoriaRepository categorias;

    public ProductoService(ProductoRepository productos, CategoriaRepository categorias) {
        this.productos = productos;
        this.categorias = categorias;
    }

    /** Lista todos, o filtra por categoría y/o texto de búsqueda. */
    @Transactional(readOnly = true)
    public List<ProductoResponse> listar(Long categoriaId, String q) {
        List<Producto> lista;
        if (categoriaId != null) lista = productos.findByCategoriaId(categoriaId);
        else if (q != null && !q.isBlank()) lista = productos.findByNombreContainingIgnoreCase(q.trim());
        else lista = productos.findAll();
        return lista.stream().map(ProductoResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public ProductoResponse obtener(Long id) { return ProductoResponse.de(buscar(id)); }

    @Transactional
    public ProductoResponse crear(ProductoRequest req) {
        Producto p = new Producto();
        aplicar(p, req);
        return ProductoResponse.de(productos.save(p));
    }

    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest req) {
        Producto p = buscar(id);
        aplicar(p, req);
        return ProductoResponse.de(productos.save(p));
    }

    @Transactional
    public void eliminar(Long id) {
        buscar(id);
        productos.deleteById(id);
    }

    private void aplicar(Producto p, ProductoRequest req) {
        if (req.precioOferta() != null && req.precioOferta() > req.precio()) {
            throw new ReglaNegocioException("El precio de oferta no puede ser mayor al precio normal");
        }
        Categoria c = categorias.findById(req.categoriaId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría " + req.categoriaId() + " no existe"));
        p.setNombre(req.nombre().trim());
        p.setDescripcion(req.descripcion());
        p.setPrecio(req.precio());
        p.setPrecioOferta(req.precioOferta());
        p.setImagen(req.imagen());
        p.setCategoria(c);
        aplicarTallas(p, req.tallas());
    }

    /** Sincroniza las tallas: actualiza las existentes, agrega las nuevas y quita las que ya no vienen. */
    private void aplicarTallas(Producto p, List<TallaStock> nuevas) {
        Set<String> vistas = new HashSet<>();
        for (TallaStock t : nuevas) {
            if (!vistas.add(t.talla().trim().toUpperCase())) {
                throw new ReglaNegocioException("La talla " + t.talla().trim() + " está repetida");
            }
        }
        p.getTallas().removeIf(existente -> !vistas.contains(existente.getTalla().toUpperCase()));
        for (TallaStock t : nuevas) {
            String nombre = t.talla().trim().toUpperCase();
            ProductoTalla actual = p.buscarTalla(nombre);
            if (actual != null) actual.setStock(t.stock());
            else p.getTallas().add(new ProductoTalla(p, nombre, t.stock()));
        }
    }

    private Producto buscar(Long id) {
        return productos.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Producto " + id + " no existe"));
    }
}

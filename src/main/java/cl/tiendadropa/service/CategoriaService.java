package cl.tiendadropa.service;

import cl.tiendadropa.dto.CategoriaRequest;
import cl.tiendadropa.dto.CategoriaResponse;
import cl.tiendadropa.exception.RecursoNoEncontradoException;
import cl.tiendadropa.exception.ReglaNegocioException;
import cl.tiendadropa.model.Categoria;
import cl.tiendadropa.repository.CategoriaRepository;
import cl.tiendadropa.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository categorias;
    private final ProductoRepository productos;

    public CategoriaService(CategoriaRepository categorias, ProductoRepository productos) {
        this.categorias = categorias;
        this.productos = productos;
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listar() {
        return categorias.findAll().stream().map(CategoriaResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public CategoriaResponse obtener(Long id) { return CategoriaResponse.de(buscar(id)); }

    @Transactional
    public CategoriaResponse crear(CategoriaRequest req) {
        if (categorias.existsByNombreIgnoreCase(req.nombre())) throw new ReglaNegocioException("La categoría ya existe");
        return CategoriaResponse.de(categorias.save(new Categoria(req.nombre().trim())));
    }

    @Transactional
    public CategoriaResponse actualizar(Long id, CategoriaRequest req) {
        Categoria c = buscar(id);
        c.setNombre(req.nombre().trim());
        return CategoriaResponse.de(categorias.save(c));
    }

    @Transactional
    public void eliminar(Long id) {
        buscar(id);
        if (productos.existsByCategoriaId(id)) {
            throw new ReglaNegocioException("No se puede eliminar: la categoría tiene productos");
        }
        categorias.deleteById(id);
    }

    private Categoria buscar(Long id) {
        return categorias.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Categoría " + id + " no existe"));
    }
}

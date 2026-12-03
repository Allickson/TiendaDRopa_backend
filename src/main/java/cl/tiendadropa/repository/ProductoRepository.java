package cl.tiendadropa.repository;

import cl.tiendadropa.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    List<Producto> findByCategoriaId(Long categoriaId);
    List<Producto> findByNombreContainingIgnoreCase(String texto);
    boolean existsByCategoriaId(Long categoriaId);
}

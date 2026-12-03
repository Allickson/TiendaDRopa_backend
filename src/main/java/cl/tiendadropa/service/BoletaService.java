package cl.tiendadropa.service;

import cl.tiendadropa.dto.BoletaRequest;
import cl.tiendadropa.dto.BoletaResponse;
import cl.tiendadropa.exception.RecursoNoEncontradoException;
import cl.tiendadropa.exception.ReglaNegocioException;
import cl.tiendadropa.model.*;
import cl.tiendadropa.repository.BoletaRepository;
import cl.tiendadropa.repository.ProductoRepository;
import cl.tiendadropa.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Lógica de negocio de las compras:
 *  - el total se calcula en el servidor con los precios de la base de datos (no se confía en el frontend)
 *  - se valida y descuenta el stock de la talla elegida en la misma transacción (si algo falla, no se guarda nada)
 */
@Service
public class BoletaService {

    private static final Set<String> ESTADOS = Set.of("PAGADA", "ENVIADA", "ENTREGADA", "ANULADA");

    private final BoletaRepository boletas;
    private final ProductoRepository productos;
    private final UsuarioRepository usuarios;

    public BoletaService(BoletaRepository boletas, ProductoRepository productos, UsuarioRepository usuarios) {
        this.boletas = boletas;
        this.productos = productos;
        this.usuarios = usuarios;
    }

    @Transactional
    public BoletaResponse crear(String emailCliente, BoletaRequest req) {
        Usuario cliente = usuarios.findByEmailIgnoreCase(emailCliente)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no existe"));

        Boleta boleta = new Boleta();
        boleta.setUsuario(cliente);
        boleta.setNumeroOrden("ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        boleta.setFecha(LocalDateTime.now());
        boleta.setDireccionEnvio(req.direccion());
        boleta.setRegionEnvio(req.region());
        boleta.setComunaEnvio(req.comuna());

        int total = 0;
        for (BoletaRequest.Item item : req.items()) {
            Producto p = productos.findById(item.productoId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Producto " + item.productoId() + " no existe"));
            ProductoTalla talla = p.buscarTalla(item.talla().trim());
            if (talla == null) {
                throw new RecursoNoEncontradoException("El producto " + p.getNombre() + " no tiene la talla " + item.talla());
            }
            if (talla.getStock() < item.cantidad()) {
                throw new ReglaNegocioException("Stock insuficiente de " + p.getNombre() + " talla " + talla.getTalla()
                        + " (quedan " + talla.getStock() + ")");
            }
            talla.setStock(talla.getStock() - item.cantidad());
            productos.save(p);

            DetalleBoleta d = new DetalleBoleta();
            d.setProducto(p);
            d.setTalla(talla.getTalla());
            d.setCantidad(item.cantidad());
            d.setPrecioUnitario(p.precioFinal());
            d.setSubtotal(p.precioFinal() * item.cantidad());
            boleta.agregarDetalle(d);
            total += d.getSubtotal();
        }
        boleta.setTotal(total);
        return BoletaResponse.de(boletas.save(boleta));
    }

    @Transactional(readOnly = true)
    public List<BoletaResponse> listarTodas() {
        return boletas.findAllByOrderByFechaDesc().stream().map(BoletaResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public List<BoletaResponse> listarDe(String email) {
        Usuario u = usuarios.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no existe"));
        return boletas.findByUsuarioIdOrderByFechaDesc(u.getId()).stream().map(BoletaResponse::de).toList();
    }

    /** ADMIN y VENDEDOR ven cualquier boleta; un CLIENTE solo las suyas. */
    @Transactional(readOnly = true)
    public BoletaResponse obtener(Long id, String email, boolean esPersonal) {
        Boleta b = boletas.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Boleta " + id + " no existe"));
        if (!esPersonal && !b.getUsuario().getEmail().equalsIgnoreCase(email)) {
            throw new RecursoNoEncontradoException("Boleta " + id + " no existe");
        }
        return BoletaResponse.de(b);
    }

    @Transactional
    public BoletaResponse cambiarEstado(Long id, String estado) {
        String nuevo = estado.toUpperCase();
        if (!ESTADOS.contains(nuevo)) throw new ReglaNegocioException("Estado inválido. Use: " + ESTADOS);
        Boleta b = boletas.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Boleta " + id + " no existe"));
        b.setEstado(nuevo);
        return BoletaResponse.de(boletas.save(b));
    }

    @Transactional
    public void eliminar(Long id) {
        if (!boletas.existsById(id)) throw new RecursoNoEncontradoException("Boleta " + id + " no existe");
        boletas.deleteById(id);
    }
}

package cl.tiendadropa.model;

import jakarta.persistence.*;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "producto")
public class Producto {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 100)
    private String nombre;
    @Column(length = 1000)
    private String descripcion;
    @Column(nullable = false)
    private Integer precio;
    /** Precio de oferta; null si el producto no está en oferta. */
    private Integer precioOferta;
    @Column(length = 200)
    private String imagen;
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    /** Tallas disponibles; cada una con su propio stock. */
    @OneToMany(mappedBy = "producto", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("id ASC")
    @Fetch(FetchMode.SUBSELECT) // consulta aparte: evita "multiple bag fetch" con Boleta.detalles
    private List<ProductoTalla> tallas = new ArrayList<>();

    public Producto() {}

    /** Stock total = suma del stock de todas las tallas. */
    public int getStock() { return tallas.stream().mapToInt(ProductoTalla::getStock).sum(); }

    public List<ProductoTalla> getTallas() { return tallas; }

    public ProductoTalla buscarTalla(String talla) {
        return tallas.stream().filter(t -> t.getTalla().equalsIgnoreCase(talla)).findFirst().orElse(null);
    }

    /** Precio que realmente se cobra. */
    public int precioFinal() { return precioOferta != null ? precioOferta : precio; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public Integer getPrecio() { return precio; }
    public void setPrecio(Integer precio) { this.precio = precio; }
    public Integer getPrecioOferta() { return precioOferta; }
    public void setPrecioOferta(Integer precioOferta) { this.precioOferta = precioOferta; }
    public String getImagen() { return imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }
    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
}

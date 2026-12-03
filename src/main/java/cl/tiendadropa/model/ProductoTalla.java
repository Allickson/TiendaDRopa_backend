package cl.tiendadropa.model;

import jakarta.persistence.*;

/** Una talla de un producto con su propio stock (ej.: Polera, talla M, 8 unidades). */
@Entity
@Table(name = "producto_talla",
        uniqueConstraints = @UniqueConstraint(columnNames = {"producto_id", "talla"}))
public class ProductoTalla {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "producto_id")
    private Producto producto;
    @Column(nullable = false, length = 10)
    private String talla;
    @Column(nullable = false)
    private Integer stock;

    public ProductoTalla() {}

    public ProductoTalla(Producto producto, String talla, int stock) {
        this.producto = producto;
        this.talla = talla;
        this.stock = stock;
    }

    public Long getId() { return id; }
    public Producto getProducto() { return producto; }
    public void setProducto(Producto producto) { this.producto = producto; }
    public String getTalla() { return talla; }
    public void setTalla(String talla) { this.talla = talla; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
}

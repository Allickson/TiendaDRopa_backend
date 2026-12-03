package cl.tiendadropa.config;

import cl.tiendadropa.model.*;
import cl.tiendadropa.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Carga datos de ejemplo la primera vez (si las tablas están vacías). */
@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner cargarDatos(CategoriaRepository categorias, ProductoRepository productos,
                                  UsuarioRepository usuarios, PasswordEncoder encoder) {
        return args -> {
            if (usuarios.count() == 0) {
                usuarios.save(usuario("11111111-1".replace("-", ""), "Admin", "Tienda", "admin@tienda.cl", "admin123", Rol.ADMIN, encoder));
                usuarios.save(usuario("22222222-2".replace("-", ""), "Vendedor", "Tienda", "vendedor@tienda.cl", "vende123", Rol.VENDEDOR, encoder));
                usuarios.save(usuario("12345678-5".replace("-", ""), "Clienta", "Demo", "cliente@tienda.cl", "cliente123", Rol.CLIENTE, encoder));
            }
            if (categorias.count() == 0) {
                // Orden alfabético (ids 1 a 10)
                Categoria blusas = categorias.save(new Categoria("Blusas"));
                Categoria buzos = categorias.save(new Categoria("Buzos"));
                Categoria chaquetas = categorias.save(new Categoria("Chaquetas"));
                Categoria faldas = categorias.save(new Categoria("Faldas"));
                Categoria jeans = categorias.save(new Categoria("Jeans"));
                Categoria pantalones = categorias.save(new Categoria("Pantalones"));
                Categoria poleras = categorias.save(new Categoria("Poleras"));
                Categoria polerones = categorias.save(new Categoria("Polerones"));
                Categoria sweaters = categorias.save(new Categoria("Sweaters"));
                Categoria vestidos = categorias.save(new Categoria("Vestidos"));
                productos.save(producto("Blusa Loose Cuello V Blanca", "Blusa sin mangas de corte suelto con cuello en V y lazo. Tela liviana con lunares, ideal para el verano.", 12990, null, "Blusa Loose Sin Mangas Cuello V Mujer Blanco.webp", blusas, TALLAS_ROPA, 5, 8, 6, 3));
                productos.save(producto("Blusa Corset Blanca", "Blusa de tirantes con diseño corset y volante en la base. Se ve bien con jeans o con falda.", 11990, 8990, "Blusa Mujer Corset Blanco.webp", blusas, TALLAS_ROPA, 4, 7, 5, 2));
                productos.save(producto("Blusa Slim Café con Lunares", "Blusa sin mangas de corte ajustado y cuello redondo, con botones al frente.", 10990, null, "Blusa Slim Sin Mangas Cuello Redondo Mujer Café.webp", blusas, TALLAS_ROPA, 6, 9, 7, 4));
                productos.save(producto("Chaqueta de Mezclilla Clásica", "Chaqueta de mezclilla azul de corte ajustado, con botones y bolsillos al pecho.", 29990, null, "Chaqueta Mujer Clásica Azul.webp", chaquetas, TALLAS_ROPA, 3, 6, 4, 0));
                productos.save(producto("Chaqueta Beige Efecto Pelo", "Chaqueta corta beige con textura suave efecto pelo, perfecta para los días fríos.", 34990, 27990, "Chaqueta Mujer Pelo Si Beige.webp", chaquetas, TALLAS_ROPA, 8, 10, 6, 2));
                productos.save(producto("Chaqueta Camel con Cinturón", "Chaqueta camel con doble botonadura y cinturón para marcar la cintura.", 39990, null, "Chaqueta Mujer Regular Camel.webp", chaquetas, TALLAS_ROPA, 5, 6, 5, 3));
                productos.save(producto("Falda Juvenil Café", "Falda corta café con volantes y cintura elástica. Cómoda y fácil de combinar.", 12990, null, "Falda Juvenil Mujer Café.webp", faldas, TALLAS_ROPA, 5, 8, 6, 3));
                productos.save(producto("Falda Juvenil Crudo con Lunares", "Falda corta color crudo con lunares y volantes. Liviana y con mucho movimiento.", 12990, 9990, "Falda Juvenil Mujer Crudo.webp", faldas, TALLAS_ROPA, 4, 7, 5, 2));
                productos.save(producto("Falda Negra con Cinturón", "Falda corta negra con terminación tipo cuero y cinturón incluido.", 15990, null, "Falda Mujer Cinturón Negro.webp", faldas, TALLAS_ROPA, 6, 9, 7, 4));
                productos.save(producto("Jeans Flare Lila", "Jeans de corte flare en color lila, cintura alta y tela elástica.", 21990, null, "Jeans Flare Monse Mujer Lila.webp", jeans, TALLAS_PANTALON, 3, 6, 4, 0));
                productos.save(producto("Jeans Flare Azul Oscuro", "Jeans azul oscuro de corte flare con cinturón y costuras al frente.", 24990, null, "Jeans Flare Mujer Azul Oscuro.webp", jeans, TALLAS_PANTALON, 8, 10, 6, 2));
                productos.save(producto("Jeans Superskinny Gris", "Jeans gris de corte superskinny, tiro alto y tela con elasticidad.", 14990, null, "Jeans Superskinny Mujer Gris.webp", jeans, TALLAS_PANTALON, 5, 6, 5, 3));
                productos.save(producto("Pantalón Buzo Recto con Strass Negro", "Pantalón buzo negro de calce recto con detalles de strass en los costados.", 19990, null, "Pantalón Buzo Mujer Calce Recto Con Strass Negro.webp", buzos, TALLAS_ROPA, 5, 8, 6, 3));
                productos.save(producto("Pantalón Buzo Wide Leg Café", "Pantalón buzo café de pierna ancha con franjas laterales y cintura elástica.", 17990, null, "Pantalón Buzo Mujer Wide Leg Café.webp", buzos, TALLAS_ROPA, 4, 7, 5, 2));
                productos.save(producto("Pantalón Buzo Wide Leg Crema", "Pantalón buzo color crema de pierna ancha, muy cómodo para todos los días.", 17990, 13990, "Pantalón Buzo Mujer Wide Leg Crema.webp", buzos, TALLAS_ROPA, 6, 9, 7, 4));
                productos.save(producto("Pantalón Calce Amplio Café", "Pantalón café de calce amplio con pinzas y cinturón, tela de vestir.", 22990, null, "Pantalón Calce Amplio Mujer Café.webp", pantalones, TALLAS_PANTALON, 3, 6, 4, 0));
                productos.save(producto("Pantalón Calce Amplio Negro", "Pantalón negro de calce amplio, tela liviana y caída suave.", 22990, null, "Pantalón Calce Amplio Mujer Negro.webp", pantalones, TALLAS_PANTALON, 8, 10, 6, 2));
                productos.save(producto("Pantalón Calce Recto Beige", "Pantalón beige de calce recto y pierna larga, se combina con todo.", 21990, null, "Pantalón Calce Recto Mujer Beige.webp", pantalones, TALLAS_PANTALON, 5, 6, 5, 3));
                productos.save(producto("Polerón Full Zipper Café", "Polerón café con cierre completo y franjas en crema, con capucha.", 24990, null, "Polerón Mujer Full Zipper Café.webp", polerones, TALLAS_ROPA, 5, 8, 6, 3));
                productos.save(producto("Polerón Slim Café Efecto Terciopelo", "Polerón ajustado con capucha y cierre, tela suave efecto terciopelo.", 22990, null, "Polerón Mujer Slim Café.webp", polerones, TALLAS_ROPA, 4, 7, 5, 2));
                productos.save(producto("Polerón Crudo con Estampado", "Polerón crudo de calce regular con estampado al frente y puños elásticos.", 19990, null, "Polerón Regular Mujer Hello Kitty Crudo.webp", polerones, TALLAS_ROPA, 6, 9, 7, 4));
                productos.save(producto("Polera Sin Mangas Cuello V Negra", "Polera negra sin mangas con cuello en V y detalle de encaje.", 9990, null, "Polera Sin Mangas Cuello V Mujer Negro.webp", poleras, TALLAS_ROPA, 3, 6, 4, 0));
                productos.save(producto("Polera Slim Crema con Estampado", "Polera crema de calce ajustado con estampado de frutillas.", 8990, 6990, "Polera Slim Mujer Crema.webp", poleras, TALLAS_ROPA, 8, 10, 6, 2));
                productos.save(producto("Polera Halter Café con Lunares", "Polera halter ajustada color café con lunares, ideal para salir.", 9990, null, "Polera Tight Sin Mangas Cuello Halter Mujer Café.webp", poleras, TALLAS_ROPA, 5, 6, 5, 3));
                productos.save(producto("Sweater Hombro Descubierto Crudo", "Sweater tejido crudo ajustado con hombros descubiertos.", 18990, null, "Sweater Mujer Ajustado Hombro Descubierto Crudo.webp", sweaters, TALLAS_ROPA, 5, 8, 6, 3));
                productos.save(producto("Sweater Regular Café Cuello V", "Sweater café de calce regular con cuello en V, tejido suave y calentito.", 16990, null, "Sweater Mujer Regular Café.webp", sweaters, TALLAS_ROPA, 4, 7, 5, 2));
                productos.save(producto("Sweater Slim Negro Hombro Descubierto", "Sweater negro ajustado de manga larga con hombros descubiertos.", 17990, 13990, "Sweater Mujer Slim Negro.webp", sweaters, TALLAS_ROPA, 6, 9, 7, 4));
                productos.save(producto("Vestido Largo Café de Tirantes", "Vestido largo café de tirantes con falda de encaje semitransparente.", 24990, null, "Vestido Falda Larga Mujer Café.webp", vestidos, TALLAS_ROPA, 3, 6, 4, 0));
                productos.save(producto("Vestido Midi Café", "Vestido midi café sin mangas con falda de caída suave.", 22990, null, "Vestido Falda Midi Mujer Café.webp", vestidos, TALLAS_ROPA, 8, 10, 6, 2));
                productos.save(producto("Vestido Coral Corto", "Vestido corto color coral con tirantes finos y escote en pico.", 19990, 14990, "Vestido Falda Mujer Coral.webp", vestidos, TALLAS_ROPA, 5, 6, 5, 3));
            }
        };
    }

    private Usuario usuario(String run, String nombre, String apellidos, String email, String pass, Rol rol, PasswordEncoder enc) {
        Usuario u = new Usuario();
        u.setRun(run);
        u.setNombre(nombre);
        u.setApellidos(apellidos);
        u.setEmail(email);
        u.setPassword(enc.encode(pass));
        u.setRol(rol);
        u.setRegion("Región Metropolitana de Santiago");
        u.setComuna("Maipú");
        u.setDireccion("Av. Pajaritos 1234");
        return u;
    }

    private static final String[] TALLAS_ROPA = {"S", "M", "L", "XL"};
    private static final String[] TALLAS_PANTALON = {"38", "40", "42", "44"};

    /** stocks: un valor por cada talla, en el mismo orden. */
    private Producto producto(String nombre, String desc, int precio, Integer oferta, String img, Categoria c,
                              String[] tallas, int... stocks) {
        Producto p = new Producto();
        p.setNombre(nombre);
        p.setDescripcion(desc);
        p.setPrecio(precio);
        p.setPrecioOferta(oferta);
        p.setImagen(img);
        p.setCategoria(c);
        for (int i = 0; i < tallas.length; i++) p.getTallas().add(new ProductoTalla(p, tallas[i], stocks[i]));
        return p;
    }
}

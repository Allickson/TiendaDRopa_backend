package cl.tiendadropa;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Lógica de negocio de la compra: total calculado en el servidor y control de stock. */
@SpringBootTest
@AutoConfigureMockMvc
class BoletaIT {

    @Autowired MockMvc mvc;

    private JsonNode productoPorNombre(String nombre) throws Exception {
        for (JsonNode p : AyudaPruebas.productos(mvc)) if (p.get("nombre").asText().equals(nombre)) return p;
        throw new IllegalStateException("No existe el producto " + nombre);
    }

    /** Cada prueba crea su propio producto, así no depende de los datos de ejemplo del seeder. */
    private JsonNode crearProducto(String nombre, int precio, Integer oferta, String tallas) throws Exception {
        String cuerpo = "{\"nombre\":\"" + nombre + "\",\"descripcion\":\"Producto de prueba\",\"precio\":" + precio
                + (oferta != null ? ",\"precioOferta\":" + oferta : "")
                + ",\"tallas\":" + tallas + ",\"categoriaId\":1}";
        mvc.perform(post("/api/v1/productos").header("Authorization", "Bearer " + AyudaPruebas.tokenAdmin(mvc))
                .contentType("application/json").content(cuerpo)).andExpect(status().isCreated());
        return productoPorNombre(nombre);
    }

    private String primeraTalla(JsonNode producto) { return producto.get("tallas").get(0).get("talla").asText(); }

    private String compra(long productoId, String talla, int cantidad) {
        return "{\"direccion\":\"Av. Siempre Viva 123\",\"region\":\"Región Metropolitana de Santiago\","
                + "\"comuna\":\"Maipú\",\"items\":[{\"productoId\":" + productoId + ",\"talla\":\"" + talla
                + "\",\"cantidad\":" + cantidad + "}]}";
    }

    @Test
    void compraCalculaTotalConPrecioDeOfertaYDescuentaStock() throws Exception {
        JsonNode blusa = crearProducto("Blusa Test", 7990, 5990, "[{\"talla\":\"S\",\"stock\":4},{\"talla\":\"M\",\"stock\":8}]");
        int stockAntes = blusa.get("stock").asInt();
        String auth = "Bearer " + AyudaPruebas.tokenCliente(mvc);

        mvc.perform(post("/api/v1/boletas").header("Authorization", auth).contentType("application/json")
                        .content(compra(blusa.get("id").asLong(), primeraTalla(blusa), 2)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.total").value(5990 * 2))
                .andExpect(jsonPath("$.detalles[0].cantidad").value(2))
                .andExpect(jsonPath("$.detalles[0].talla").value(primeraTalla(blusa)));

        assertEquals(stockAntes - 2, productoPorNombre("Blusa Test").get("stock").asInt());
    }

    @Test
    void stockInsuficienteDa409YNoDescuentaNada() throws Exception {
        JsonNode polera = crearProducto("Polera Test 1", 7990, null, "[{\"talla\":\"S\",\"stock\":6},{\"talla\":\"M\",\"stock\":10}]");
        int stockAntes = polera.get("stock").asInt();
        String auth = "Bearer " + AyudaPruebas.tokenCliente(mvc);

        mvc.perform(post("/api/v1/boletas").header("Authorization", auth).contentType("application/json")
                        .content(compra(polera.get("id").asLong(), primeraTalla(polera), 9999)))
                .andExpect(status().isConflict());

        assertEquals(stockAntes, productoPorNombre("Polera Test 1").get("stock").asInt());
    }

    @Test
    void elStockSeDescuentaSoloDeLaTallaComprada() throws Exception {
        JsonNode pantalon = crearProducto("Pantalon Test", 19990, null, "[{\"talla\":\"38\",\"stock\":5},{\"talla\":\"40\",\"stock\":7},{\"talla\":\"42\",\"stock\":5}]");
        JsonNode tallaAntes = pantalon.get("tallas").get(1);   // la segunda talla
        JsonNode otraAntes = pantalon.get("tallas").get(0);
        String auth = "Bearer " + AyudaPruebas.tokenCliente(mvc);

        mvc.perform(post("/api/v1/boletas").header("Authorization", auth).contentType("application/json")
                        .content(compra(pantalon.get("id").asLong(), tallaAntes.get("talla").asText(), 1)))
                .andExpect(status().isCreated());

        JsonNode despues = productoPorNombre("Pantalon Test");
        assertEquals(tallaAntes.get("stock").asInt() - 1, despues.get("tallas").get(1).get("stock").asInt());
        assertEquals(otraAntes.get("stock").asInt(), despues.get("tallas").get(0).get("stock").asInt());
    }

    @Test
    void tallaInexistenteDa404() throws Exception {
        JsonNode polera = crearProducto("Polera Test 2", 7990, null, "[{\"talla\":\"S\",\"stock\":6}]");
        String auth = "Bearer " + AyudaPruebas.tokenCliente(mvc);
        mvc.perform(post("/api/v1/boletas").header("Authorization", auth).contentType("application/json")
                        .content(compra(polera.get("id").asLong(), "XXXL", 1)))
                .andExpect(status().isNotFound());
    }

    @Test
    void carritoVacioDa400() throws Exception {
        String auth = "Bearer " + AyudaPruebas.tokenCliente(mvc);
        mvc.perform(post("/api/v1/boletas").header("Authorization", auth).contentType("application/json")
                        .content("{\"items\":[]}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void clienteVeSoloSusComprasYElVendedorVeTodas() throws Exception {
        JsonNode falda = crearProducto("Falda Test", 8990, null, "[{\"talla\":\"M\",\"stock\":5}]");
        String cliente = "Bearer " + AyudaPruebas.tokenCliente(mvc);
        String creada = mvc.perform(post("/api/v1/boletas").header("Authorization", cliente)
                        .contentType("application/json").content(compra(falda.get("id").asLong(), primeraTalla(falda), 1)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long id = AyudaPruebas.JSON.readTree(creada).get("id").asLong();

        mvc.perform(get("/api/v1/boletas/mis-compras").header("Authorization", cliente))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].clienteEmail").value("cliente@tienda.cl"));

        String vendedor = "Bearer " + AyudaPruebas.tokenVendedor(mvc);
        mvc.perform(get("/api/v1/boletas/" + id).header("Authorization", vendedor))
                .andExpect(status().isOk()).andExpect(jsonPath("$.numeroOrden").exists());

        // otra persona (admin como cliente distinto no aplica); un cliente nuevo no debe ver la boleta ajena
        mvc.perform(post("/api/v1/auth/register").contentType("application/json")
                .content("{\"run\":\"19011022-2\",\"nombre\":\"Otro\",\"apellidos\":\"Cliente\","
                        + "\"email\":\"otro@mail.cl\",\"password\":\"1234\"}")).andExpect(status().isCreated());
        String otro = "Bearer " + AyudaPruebas.token(mvc, "otro@mail.cl", "1234");
        mvc.perform(get("/api/v1/boletas/" + id).header("Authorization", otro)).andExpect(status().isNotFound());
    }
}

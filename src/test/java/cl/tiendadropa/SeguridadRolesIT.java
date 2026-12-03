package cl.tiendadropa;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Comprueba la matriz de permisos: Administrador, Vendedor, Cliente y visitante. */
@SpringBootTest
@AutoConfigureMockMvc
class SeguridadRolesIT {

    @Autowired MockMvc mvc;

    private static final String NUEVO_PRODUCTO =
            "{\"nombre\":\"Chaqueta\",\"descripcion\":\"Prueba\",\"precio\":29990,\"tallas\":[{\"talla\":\"M\",\"stock\":5}],\"categoriaId\":1}";

    private String bearer(String token) { return "Bearer " + token; }

    @Test
    void visitanteVeProductosPeroNoOrdenes() throws Exception {
        mvc.perform(get("/api/v1/productos")).andExpect(status().isOk());
        mvc.perform(get("/api/v1/boletas")).andExpect(status().isUnauthorized());
    }

    @Test
    void visitanteNoPuedeCrearProductos() throws Exception {
        mvc.perform(post("/api/v1/productos").contentType("application/json").content(NUEVO_PRODUCTO))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void clienteNoPuedeCrearProductosNiVerOrdenesDeTodos() throws Exception {
        String t = AyudaPruebas.tokenCliente(mvc);
        mvc.perform(post("/api/v1/productos").header("Authorization", bearer(t))
                .contentType("application/json").content(NUEVO_PRODUCTO)).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/boletas").header("Authorization", bearer(t))).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/usuarios").header("Authorization", bearer(t))).andExpect(status().isForbidden());
    }

    @Test
    void vendedorVeProductosYOrdenesPeroNoModifica() throws Exception {
        String t = AyudaPruebas.tokenVendedor(mvc);
        mvc.perform(get("/api/v1/productos").header("Authorization", bearer(t))).andExpect(status().isOk());
        mvc.perform(get("/api/v1/boletas").header("Authorization", bearer(t))).andExpect(status().isOk());
        mvc.perform(post("/api/v1/productos").header("Authorization", bearer(t))
                .contentType("application/json").content(NUEVO_PRODUCTO)).andExpect(status().isForbidden());
        mvc.perform(delete("/api/v1/productos/1").header("Authorization", bearer(t))).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/usuarios").header("Authorization", bearer(t))).andExpect(status().isForbidden());
    }

    @Test
    void adminTieneAccesoTotal() throws Exception {
        String t = AyudaPruebas.tokenAdmin(mvc);
        mvc.perform(get("/api/v1/usuarios").header("Authorization", bearer(t))).andExpect(status().isOk());
        mvc.perform(get("/api/v1/boletas").header("Authorization", bearer(t))).andExpect(status().isOk());
        mvc.perform(post("/api/v1/productos").header("Authorization", bearer(t))
                .contentType("application/json").content(NUEVO_PRODUCTO)).andExpect(status().isCreated());
    }

    @Test
    void tokenFalsoDa401() throws Exception {
        mvc.perform(get("/api/v1/boletas").header("Authorization", "Bearer esto.no.es.un.token"))
                .andExpect(status().isUnauthorized());
    }
}

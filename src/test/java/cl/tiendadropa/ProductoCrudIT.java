package cl.tiendadropa;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Recorre el CRUD completo de productos como administrador. */
@SpringBootTest
@AutoConfigureMockMvc
class ProductoCrudIT {

    @Autowired MockMvc mvc;

    @Test
    void crearLeerActualizarYEliminar() throws Exception {
        String auth = "Bearer " + AyudaPruebas.tokenAdmin(mvc);
        String cuerpo = "{\"nombre\":\"Chaleco\",\"descripcion\":\"Chaleco de lana\",\"precio\":17990,"
                + "\"tallas\":[{\"talla\":\"M\",\"stock\":7},{\"talla\":\"L\",\"stock\":3}],\"imagen\":\"chaleco.png\",\"categoriaId\":2}";

        // CREATE
        String creado = mvc.perform(post("/api/v1/productos").header("Authorization", auth)
                        .contentType("application/json").content(cuerpo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Chaleco"))
                .andReturn().getResponse().getContentAsString();
        long id = AyudaPruebas.JSON.readTree(creado).get("id").asLong();

        // READ (el stock total es la suma de las tallas)
        mvc.perform(get("/api/v1/productos/" + id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.precio").value(17990))
                .andExpect(jsonPath("$.stock").value(10))
                .andExpect(jsonPath("$.tallas.length()").value(2));

        // UPDATE
        mvc.perform(put("/api/v1/productos/" + id).header("Authorization", auth).contentType("application/json")
                        .content(cuerpo.replace("17990", "15990")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.precio").value(15990));

        // DELETE
        mvc.perform(delete("/api/v1/productos/" + id).header("Authorization", auth)).andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/productos/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void productoInvalidoDa400ConDetalleDeCampos() throws Exception {
        String auth = "Bearer " + AyudaPruebas.tokenAdmin(mvc);
        mvc.perform(post("/api/v1/productos").header("Authorization", auth).contentType("application/json")
                        .content("{\"nombre\":\"\",\"precio\":-5,\"tallas\":[{\"talla\":\"M\",\"stock\":1}],\"categoriaId\":1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalle.nombre").exists())
                .andExpect(jsonPath("$.detalle.precio").exists());
    }

    @Test
    void sinTallasDa400YTallaRepetidaDa409() throws Exception {
        String auth = "Bearer " + AyudaPruebas.tokenAdmin(mvc);
        mvc.perform(post("/api/v1/productos").header("Authorization", auth).contentType("application/json")
                        .content("{\"nombre\":\"X\",\"precio\":1000,\"tallas\":[],\"categoriaId\":1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalle.tallas").exists());
        mvc.perform(post("/api/v1/productos").header("Authorization", auth).contentType("application/json")
                        .content("{\"nombre\":\"X\",\"precio\":1000,\"categoriaId\":1,"
                                + "\"tallas\":[{\"talla\":\"M\",\"stock\":1},{\"talla\":\"m\",\"stock\":2}]}"))
                .andExpect(status().isConflict());
    }

    @Test
    void actualizarTallasAgregaQuitaYCambiaStock() throws Exception {
        String auth = "Bearer " + AyudaPruebas.tokenAdmin(mvc);
        String base = "{\"nombre\":\"Short\",\"precio\":9990,\"categoriaId\":3,\"tallas\":%s}";
        String creado = mvc.perform(post("/api/v1/productos").header("Authorization", auth).contentType("application/json")
                        .content(String.format(base, "[{\"talla\":\"S\",\"stock\":2},{\"talla\":\"M\",\"stock\":4}]")))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long id = AyudaPruebas.JSON.readTree(creado).get("id").asLong();

        mvc.perform(put("/api/v1/productos/" + id).header("Authorization", auth).contentType("application/json")
                        .content(String.format(base, "[{\"talla\":\"M\",\"stock\":10},{\"talla\":\"L\",\"stock\":1}]")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(11))
                .andExpect(jsonPath("$.tallas.length()").value(2))
                .andExpect(jsonPath("$.tallas[0].talla").value("M"))
                .andExpect(jsonPath("$.tallas[0].stock").value(10));
    }

    @Test
    void jsonMalFormadoDa400YNoSeConfundeConUn401() throws Exception {
        String auth = "Bearer " + AyudaPruebas.tokenAdmin(mvc);
        mvc.perform(post("/api/v1/productos").header("Authorization", auth).contentType("application/json")
                        .content("{esto no es json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").exists());
    }

    @Test
    void ofertaMayorAlPrecioDa409() throws Exception {
        String auth = "Bearer " + AyudaPruebas.tokenAdmin(mvc);
        mvc.perform(post("/api/v1/productos").header("Authorization", auth).contentType("application/json")
                        .content("{\"nombre\":\"X\",\"precio\":1000,\"precioOferta\":2000,\"tallas\":[{\"talla\":\"M\",\"stock\":1}],\"categoriaId\":1}"))
                .andExpect(status().isConflict());
    }

    @Test
    void filtraPorCategoriaYBusca() throws Exception {
        JsonNode todos = AyudaPruebas.productos(mvc);
        assertTrue(todos.size() >= 6);
        String porTexto = mvc.perform(get("/api/v1/productos").param("q", "poler")).andReturn().getResponse().getContentAsString();
        assertTrue(AyudaPruebas.JSON.readTree(porTexto).size() >= 1);
        String porCategoria = mvc.perform(get("/api/v1/productos").param("categoriaId", "1")).andReturn().getResponse().getContentAsString();
        for (JsonNode p : AyudaPruebas.JSON.readTree(porCategoria)) assertEquals(1, p.get("categoriaId").asLong());
    }
}

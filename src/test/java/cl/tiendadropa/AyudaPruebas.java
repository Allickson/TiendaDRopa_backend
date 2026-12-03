package cl.tiendadropa;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/** Funciones comunes para las pruebas de integración. */
public final class AyudaPruebas {
    public static final ObjectMapper JSON = new ObjectMapper();

    private AyudaPruebas() {}

    public static JsonNode login(MockMvc mvc, String email, String password) throws Exception {
        String cuerpo = mvc.perform(post("/api/v1/auth/login")
                        .contentType("application/json")
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                .andReturn().getResponse().getContentAsString();
        return JSON.readTree(cuerpo);
    }

    public static String token(MockMvc mvc, String email, String password) throws Exception {
        return login(mvc, email, password).get("accessToken").asText();
    }

    public static String tokenAdmin(MockMvc mvc) throws Exception { return token(mvc, "admin@tienda.cl", "admin123"); }
    public static String tokenVendedor(MockMvc mvc) throws Exception { return token(mvc, "vendedor@tienda.cl", "vende123"); }
    public static String tokenCliente(MockMvc mvc) throws Exception { return token(mvc, "cliente@tienda.cl", "cliente123"); }

    public static JsonNode productos(MockMvc mvc) throws Exception {
        String cuerpo = mvc.perform(get("/api/v1/productos")).andReturn().getResponse().getContentAsString();
        return JSON.readTree(cuerpo);
    }
}

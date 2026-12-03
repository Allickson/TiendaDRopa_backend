package cl.tiendadropa;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerIT {

    @Autowired MockMvc mvc;

    @Test
    void loginCorrectoDevuelveTokensYRol() throws Exception {
        JsonNode r = AyudaPruebas.login(mvc, "admin@tienda.cl", "admin123");
        assertFalse(r.get("accessToken").asText().isBlank());
        assertFalse(r.get("refreshToken").asText().isBlank());
        assertEquals("ADMIN", r.get("usuario").get("rol").asText());
        assertFalse(r.get("usuario").has("password"), "nunca se devuelve la contraseña");
    }

    @Test
    void loginConClaveIncorrectaDa401() throws Exception {
        mvc.perform(post("/api/v1/auth/login").contentType("application/json")
                        .content("{\"email\":\"admin@tienda.cl\",\"password\":\"mala\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void registroConRunInvalidoDa409() throws Exception {
        mvc.perform(post("/api/v1/auth/register").contentType("application/json")
                        .content("{\"run\":\"12345678-9\",\"nombre\":\"Ana\",\"apellidos\":\"Soto\","
                                + "\"email\":\"ana@mail.cl\",\"password\":\"1234\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void registroConDatosFaltantesDa400() throws Exception {
        mvc.perform(post("/api/v1/auth/register").contentType("application/json").content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void registroValidoCreaClienteYNoPermiteElegirRol() throws Exception {
        mvc.perform(post("/api/v1/auth/register").contentType("application/json")
                        .content("{\"run\":\"18765432-7\",\"nombre\":\"Luz\",\"apellidos\":\"Rojas\","
                                + "\"email\":\"luz@mail.cl\",\"password\":\"abcd\",\"rol\":\"ADMIN\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.usuario.rol").value("CLIENTE"));
    }

    @Test
    void refreshConRefreshTokenEntregaTokensNuevos() throws Exception {
        String refresh = AyudaPruebas.login(mvc, "cliente@tienda.cl", "cliente123").get("refreshToken").asText();
        mvc.perform(post("/api/v1/auth/refresh").contentType("application/json")
                        .content("{\"refreshToken\":\"" + refresh + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty());
    }

    @Test
    void refreshConAccessTokenDa401() throws Exception {
        String access = AyudaPruebas.tokenCliente(mvc);
        mvc.perform(post("/api/v1/auth/refresh").contentType("application/json")
                        .content("{\"refreshToken\":\"" + access + "\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void meSinTokenDa401YConTokenDevuelveElPerfil() throws Exception {
        mvc.perform(get("/api/v1/auth/me")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/auth/me").header("Authorization", "Bearer " + AyudaPruebas.tokenCliente(mvc)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("cliente@tienda.cl"));
    }
}

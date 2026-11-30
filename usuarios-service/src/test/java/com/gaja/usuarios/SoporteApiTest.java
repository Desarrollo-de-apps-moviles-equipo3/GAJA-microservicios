package com.gaja.usuarios;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.gaja.usuarios.security.JwtService;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SoporteApiTest {
    @Autowired MockMvc mvc;
    @Autowired JwtService jwt;

    @Test
    void elUsuarioPuedeConsultarLaRespuestaDeSuSolicitud() throws Exception {
        String usuario = token(101L, "usuario-soporte@gaja.cl", "Cadete");
        String admin = token(1L, "admin@gaja.cl", "Administrador");
        String creada = mvc.perform(post("/api/soporte").header("Authorization", usuario)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"asunto":" Consulta de perfil ","categoria":"Mi cuenta",
                                 "descripcion":"Necesito ayuda con mi perfil","reservaId":18,
                                 "correo":"otra@gaja.cl","estado":"RESUELTA"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("NUEVA"))
                .andExpect(jsonPath("$.asunto").value("Consulta de perfil"))
                .andExpect(jsonPath("$.correo").value("usuario-soporte@gaja.cl"))
                .andExpect(jsonPath("$.reservaId").value(18))
                .andReturn().getResponse().getContentAsString();
        Number id = JsonPath.read(creada, "$.id");

        mvc.perform(get("/api/soporte/mias").header("Authorization", token(102L, "otra@gaja.cl", "Cadete")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get("/api/soporte").header("Authorization", admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id.intValue()));
        mvc.perform(get("/api/soporte").header("Authorization", usuario))
                .andExpect(status().isForbidden());
        mvc.perform(patch("/api/soporte/{id}/respuesta", id).header("Authorization", usuario)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"respuesta":"Revisa los datos del perfil"}
                                """))
                .andExpect(status().isForbidden());
        mvc.perform(patch("/api/soporte/{id}/resolver", id).header("Authorization", admin))
                .andExpect(status().isConflict());
        mvc.perform(patch("/api/soporte/{id}/respuesta", id).header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"respuesta":"Revisa los datos del perfil"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("EN_REVISION"));
        mvc.perform(get("/api/soporte/mias").header("Authorization", usuario))
                .andExpect(jsonPath("$[0].respuesta").value("Revisa los datos del perfil"));
        mvc.perform(patch("/api/soporte/{id}/resolver", id).header("Authorization", admin))
                .andExpect(status().isOk());
        mvc.perform(get("/api/soporte/mias").header("Authorization", usuario))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].estado").value("RESUELTA"))
                .andExpect(jsonPath("$[0].respuesta").value("Revisa los datos del perfil"));
    }

    @Test
    void exigeSesionYCategoriaValida() throws Exception {
        mvc.perform(get("/api/soporte/mias")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/soporte").header("Authorization", token(103L, "solicitud@gaja.cl", "Cadete"))
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"asunto":"Consulta","categoria":"Desconocida","descripcion":"Necesito ayuda"}
                                """))
                .andExpect(status().isBadRequest());
    }

    private String token(long id, String correo, String rol) {
        return "Bearer " + jwt.generar(id, correo, rol, "soporte-" + id);
    }
}

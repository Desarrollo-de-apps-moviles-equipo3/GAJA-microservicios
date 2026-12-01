package com.gaja.usuarios;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.gaja.usuarios.security.JwtService;
import com.gaja.usuarios.service.SesionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** GET /api/sesion/vigente: lo consultan espacios y reservas para saber si una sesión fue cerrada. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SesionVigenteApiTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    JwtService jwt;

    @Autowired
    SesionService sesiones;

    private String token(String idSesion) {
        return "Bearer " + jwt.generar(2L, "cadete@gaja.cl", "Cadete", idSesion);
    }

    @Test
    void conSesionVigenteResponde204() throws Exception {
        mvc.perform(get("/api/sesion/vigente").header("Authorization", token("vigente-1")))
                .andExpect(status().isNoContent());
    }

    @Test
    void sinTokenResponde401() throws Exception {
        mvc.perform(get("/api/sesion/vigente"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void conSesionCerradaResponde401() throws Exception {
        sesiones.cerrar("cerrada-1");

        mvc.perform(get("/api/sesion/vigente").header("Authorization", token("cerrada-1")))
                .andExpect(status().isUnauthorized());
    }
}

package com.example.tarea3;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class PrestamoControllerTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    private String body(String cadena) {
        return "{\"cadena\": \"" + cadena + "\"}";
    }

    @Test
    void solicitudValidaResponde200ConMensaje() throws Exception {
        mockMvc.perform(post("/api/prestamos/validar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valido").value(true))
                .andExpect(jsonPath("$.mensaje").value("Préstamo validado correctamente"))
                .andExpect(jsonPath("$.errores").doesNotExist())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void solicitudInvalidaResponde200ConErrores() throws Exception {
        mockMvc.perform(post("/api/prestamos/validar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("INF-0042,20.345.678-5,estudiante,2026-11-10,2026-11-20")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valido").value(false))
                .andExpect(jsonPath("$.mensaje").doesNotExist())
                .andExpect(jsonPath("$.errores[0].campo").value("rut_usuario"))
                .andExpect(jsonPath("$.errores[0].mensaje").value("Dígito verificador incorrecto"))
                .andExpect(jsonPath("$.errores[1].campo").value("fecha_devolucion"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void cadenaSinCincoCamposResponde400() throws Exception {
        mockMvc.perform(post("/api/prestamos/validar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("INF-0042,20.345.678-6,estudiante")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.valido").value(false))
                .andExpect(jsonPath("$.errores.length()").value(1))
                .andExpect(jsonPath("$.errores[0].campo").value("cadena"))
                .andExpect(jsonPath("$.errores[0].mensaje").value("La cadena debe contener exactamente 5 campos"));
    }

    @Test
    void solicitudSinCampoCadenaResponde400() throws Exception {
        mockMvc.perform(post("/api/prestamos/validar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.valido").value(false))
                .andExpect(jsonPath("$.errores[0].campo").value("cadena"));
    }
}

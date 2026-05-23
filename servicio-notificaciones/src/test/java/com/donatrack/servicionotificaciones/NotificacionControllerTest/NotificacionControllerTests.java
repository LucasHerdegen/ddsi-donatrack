package com.donatrack.servicionotificaciones.NotificacionControllerTest;
import com.donatrack.servicionotificaciones.Events.EventoInsigniaGanada;
import com.donatrack.servicionotificaciones.controllers.NotificacionController;
import com.donatrack.servicionotificaciones.service.ServiceNotificacionN8n;
import com.donatrack.servicionotificaciones.service.ServicioNotificaciones;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@WebMvcTest(NotificacionController.class)

public class NotificacionControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ServicioNotificaciones servicioNotificaciones;

    @MockitoBean
    private ServiceNotificacionN8n serviceNotificacionN8n;

    @Test
    void deberiaEnviarNotificacionAsignacion() throws Exception {

        String json = """
                {
                    "medio":"test@gmail.com",
                    "tipo":"EMAIL",
                    "entidad":"Fundacion Vida"
                }
                """;

        mockMvc.perform(
                        post("/notificaciones/asignacion")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isOk())
                .andExpect(content().string(
                        "Notificación enviada correctamente"
                ));

        verify(servicioNotificaciones)
                .notificar(any());
    }
    @Test
    void deberiaEnviarNotificacionMision() throws Exception {

        String json = """
                {
                    "medio":"test@gmail.com",
                    "tipo":"EMAIL",
                    "mision":"Donar 10 veces"
                }
                """;

        mockMvc.perform(
                        post("/notificaciones/mision")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isOk())
                .andExpect(content().string(
                        "Notificación de misión enviada"
                ));

        verify(servicioNotificaciones)
                .notificar(any());
    }

    @Test
    void deberiaEnviarNotificacionCategoria() throws Exception {

        String json = """
                {
                    "medio":"test@gmail.com",
                    "tipo":"EMAIL",
                    "categoria":"Platinum"
                }
                """;

        mockMvc.perform(
                        post("/notificaciones/categoria")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isOk())
                .andExpect(content().string(
                        "Notificación de categoría enviada"
                ));

        verify(servicioNotificaciones)
                .notificar(any());
    }

    @Test
    void deberiaEnviarEventoInsigniaAN8n() throws Exception {

        String json = """
                {
                    "nombreInsignia":"Experto Solidario",
                    "usuario":"Lucas"
                }
                """;

        mockMvc.perform(
                        post("/notificaciones/insignia")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isOk());

        verify(serviceNotificacionN8n)
                .enviar(any(EventoInsigniaGanada.class));
    }
}

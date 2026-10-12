package com.donatrack.frontend.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.donatrack.frontend.dto.vistas.NotificacionDto;
import com.donatrack.frontend.services.implems.NotificacionesServiceImplem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.util.List;

public class NotificacionesServiceTest {

  private NotificacionesServiceImplem service;
  private MockRestServiceServer mockServer;

  @BeforeEach
  void setUp() {
    RestClient.Builder builder = RestClient.builder().baseUrl("http://localhost:8084");
    mockServer = MockRestServiceServer.bindTo(builder).build();
    RestClient restClient = builder.build();
    service = new NotificacionesServiceImplem(restClient);
  }

  @Test
  @DisplayName("obtenerNotificaciones(id) realiza POST al endpoint /api/notificaciones/{id} y mapea titulo y contenido")
  void obtenerNotificacionesExitoso() {
    String jsonResponse = """
        [
          {
            "medio": "EMAIL",
            "fechaCreacion": "2026-10-12T20:50:15.923Z",
            "contenido": "Tu donación de 50 camperas ha sido entregada con éxito.",
            "tituloMensaje": "Donación Entregada"
          }
        ]
        """;

    mockServer.expect(requestTo("http://localhost:8084/api/notificaciones/1"))
        .andExpect(method(HttpMethod.POST))
        .andRespond(withSuccess(jsonResponse, MediaType.APPLICATION_JSON));

    List<NotificacionDto> notificaciones = service.obtenerNotificaciones(1L);

    mockServer.verify();
    assertNotNull(notificaciones);
    assertEquals(1, notificaciones.size());
    NotificacionDto noti = notificaciones.get(0);
    assertEquals("Donación Entregada", noti.titulo());
    assertEquals("Donación Entregada", noti.tituloMensaje());
    assertEquals("Tu donación de 50 camperas ha sido entregada con éxito.", noti.mensaje());
    assertEquals("Tu donación de 50 camperas ha sido entregada con éxito.", noti.contenido());
  }

  @Test
  @DisplayName("obtenerNotificaciones(null) retorna lista vacía sin invocar el servidor")
  void obtenerNotificacionesNullId() {
    List<NotificacionDto> notificaciones = service.obtenerNotificaciones(null);
    assertTrue(notificaciones.isEmpty());
  }
}

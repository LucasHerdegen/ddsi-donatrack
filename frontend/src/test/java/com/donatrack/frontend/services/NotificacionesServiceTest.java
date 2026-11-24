package com.donatrack.frontend.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withNoContent;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServiceUnavailable;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.donatrack.frontend.dto.vistas.NotificacionDto;
import com.donatrack.frontend.exceptions.BackendNoDisponibleException;
import com.donatrack.frontend.services.implems.NotificacionesServiceImplem;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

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
  @DisplayName("obtenerNotificaciones(id) realiza GET único a /api/notificaciones/{id} y mapea campos")
  void obtenerNotificacionesExitoso() {
    String jsonResponse = """
        [
          {
            "id": 7,
            "medio": "EMAIL",
            "fechaCreacion": "2026-10-12T20:50:15.923Z",
            "contenido": "Tu donación de 50 camperas ha sido entregada con éxito.",
            "tituloMensaje": "Donación Entregada",
            "leida": true
          }
        ]
        """;

    mockServer.expect(requestTo("http://localhost:8084/api/notificaciones/1"))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withSuccess(jsonResponse, MediaType.APPLICATION_JSON));

    List<NotificacionDto> notificaciones = service.obtenerNotificaciones(1L);

    mockServer.verify();
    assertNotNull(notificaciones);
    assertEquals(1, notificaciones.size());
    NotificacionDto noti = notificaciones.get(0);
    assertEquals(7L, noti.id());
    assertEquals("Donación Entregada", noti.titulo());
    assertEquals("Donación Entregada", noti.tituloMensaje());
    assertEquals("Tu donación de 50 camperas ha sido entregada con éxito.", noti.mensaje());
    assertEquals("Tu donación de 50 camperas ha sido entregada con éxito.", noti.contenido());
    assertTrue(noti.leida());
  }

  @Test
  @DisplayName("obtenerNotificaciones(null) retorna lista vacía sin invocar el servidor")
  void obtenerNotificacionesNullId() {
    List<NotificacionDto> notificaciones = service.obtenerNotificaciones(null);
    assertTrue(notificaciones.isEmpty());
  }

  @Test
  @DisplayName("Happy Path: marcarComoLeida invoca POST /api/notificaciones/{id}/leer")
  void marcarComoLeidaInvocaEndpoint() {
    mockServer.expect(requestTo("http://localhost:8084/api/notificaciones/15/leer"))
        .andExpect(method(HttpMethod.POST))
        .andRespond(withNoContent());

    service.marcarComoLeida(15L);

    mockServer.verify();
  }

  @Test
  @DisplayName("Happy Path: marcarTodasComoLeidas invoca POST /api/notificaciones/usuario/{id}/leer-todas")
  void marcarTodasComoLeidasInvocaEndpoint() {
    mockServer.expect(requestTo("http://localhost:8084/api/notificaciones/usuario/3/leer-todas"))
        .andExpect(method(HttpMethod.POST))
        .andRespond(withNoContent());

    service.marcarTodasComoLeidas(3L);

    mockServer.verify();
  }

  @Test
  @DisplayName("Happy Path: tieneNotificacionesSinLeer devuelve true cuando hay al menos una no leida y false cuando todas estan leidas")
  void tieneNotificacionesSinLeerVerificaEstado() {
    String jsonConNoLeida = """
        [
          {
            "id": 1,
            "medio": "EMAIL",
            "fechaCreacion": "2026-10-12T20:50:15",
            "contenido": "Aviso 1",
            "tituloMensaje": "Titulo 1",
            "leida": true
          },
          {
            "id": 2,
            "medio": "EMAIL",
            "fechaCreacion": "2026-10-13T10:00:00",
            "contenido": "Aviso 2",
            "tituloMensaje": "Titulo 2",
            "leida": false
          }
        ]
        """;

    String jsonTodasLeidas = """
        [
          {
            "id": 1,
            "medio": "EMAIL",
            "fechaCreacion": "2026-10-12T20:50:15",
            "contenido": "Aviso 1",
            "tituloMensaje": "Titulo 1",
            "leida": true
          }
        ]
        """;

    mockServer.expect(requestTo("http://localhost:8084/api/notificaciones/3"))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withSuccess(jsonConNoLeida, MediaType.APPLICATION_JSON));

    mockServer.expect(requestTo("http://localhost:8084/api/notificaciones/3"))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withSuccess(jsonTodasLeidas, MediaType.APPLICATION_JSON));

    assertTrue(service.tieneNotificacionesSinLeer(3L));
    assertFalse(service.tieneNotificacionesSinLeer(3L));
    assertFalse(service.tieneNotificacionesSinLeer(null));

    mockServer.verify();
  }

  @Test
  @DisplayName("Degradación: ante 503 lanza BackendNoDisponibleException y tieneSinLeer retorna false")
  void obtenerNotificacionesLanzaExcepcionYTienenSinLeerDegradaAnte503() {
    mockServer.expect(requestTo("http://localhost:8084/api/notificaciones/3"))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withServiceUnavailable());

    mockServer.expect(requestTo("http://localhost:8084/api/notificaciones/3"))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withServiceUnavailable());

    assertThrows(BackendNoDisponibleException.class, () -> service.obtenerNotificaciones(3L));
    assertFalse(service.tieneNotificacionesSinLeer(3L));

    mockServer.verify();
  }
}

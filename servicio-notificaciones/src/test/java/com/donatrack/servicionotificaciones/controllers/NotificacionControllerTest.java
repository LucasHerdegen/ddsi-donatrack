package com.donatrack.servicionotificaciones.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.donatrack.servicionotificaciones.dto.Security.JwtUserDto;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionDto;
import com.donatrack.servicionotificaciones.service.impl.NotificacionServicieImpl;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

@WebMvcTest(NotificacionController.class)
@TestPropertySource(properties =
    "jwt.secret=ZG9uYXRyYWNrLXRlc3Qtand0LXNlY3JldC1rZXktMjAyNg==")
public class NotificacionControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private NotificacionServicieImpl notificacionService;

  @Value("${jwt.secret}")
  private String jwtSecret;

  private String crearToken(Long id, String rol) {
    var key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
    return Jwts.builder()
        .claim("id", id)
        .claim("username", "test")
        .claim("email", "test@example.com")
        .claim("rol", rol)
        .subject(id.toString())
        .signWith(key)
        .compact();
  }

  @Test
  @DisplayName("POST /api/notificaciones/{id} con token dueño devuelve notificaciones")
  void postVerNotificaciones() throws Exception {
    NotificacionDto dto = new NotificacionDto(
        10L,
        "EMAIL",
        LocalDateTime.of(2026, 10, 12, 20, 50, 15),
        "Tu donación ha sido recibida",
        "Donación Confirmada",
        false
    );

    when(notificacionService.enviarNotificaciones(1L)).thenReturn(List.of(dto));

    mockMvc.perform(post("/api/notificaciones/1")
            .header("Authorization", "Bearer " + crearToken(1L, "DONANTE")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].id").value(10))
        .andExpect(jsonPath("$[0].tituloMensaje").value("Donación Confirmada"))
        .andExpect(jsonPath("$[0].contenido").value("Tu donación ha sido recibida"))
        .andExpect(jsonPath("$[0].medio").value("EMAIL"))
        .andExpect(jsonPath("$[0].leida").value(false));

    verify(notificacionService).enviarNotificaciones(1L);
  }

  @Test
  @DisplayName("Security Path: POST /api/notificaciones/{id} sin token -> 401 y usuario ajeno -> 403")
  void postVerNotificacionesSeguridad() throws Exception {
    mockMvc.perform(post("/api/notificaciones/1"))
        .andExpect(status().isUnauthorized());

    mockMvc.perform(post("/api/notificaciones/1")
            .header("Authorization", "Bearer " + crearToken(2L, "DONANTE")))
        .andExpect(status().isForbidden());

    verify(notificacionService, never()).enviarNotificaciones(1L);
  }

  @Test
  @DisplayName("GET /api/notificaciones/{id} devuelve las notificaciones del donante")
  void getVerNotificaciones() throws Exception {
    NotificacionDto dto = new NotificacionDto(
        10L,
        "EMAIL",
        LocalDateTime.of(2026, 10, 12, 20, 50, 15),
        "Tu donación ha sido recibida",
        "Donación Confirmada",
        false
    );

    when(notificacionService.enviarNotificaciones(1L)).thenReturn(List.of(dto));

    mockMvc.perform(get("/api/notificaciones/1")
            .header("Authorization", "Bearer " + crearToken(1L, "DONANTE")))
        .andExpect(status().isOk());
  }

  @Test
  @DisplayName("Failing/Security Path: GET /api/notificaciones/2 con token de usuario 1 retorna 403")
  void getVerNotificacionesUsuarioAjenoRetornaForbidden() throws Exception {
    mockMvc.perform(get("/api/notificaciones/2")
            .header("Authorization", "Bearer " + crearToken(1L, "DONANTE")))
        .andExpect(status().isForbidden());
  }

  @Test
  @DisplayName("Happy Path: POST /api/notificaciones/{id}/leer con token válido marca leída")
  void marcarComoLeidaExitoso() throws Exception {
    NotificacionDto dtoLeida = new NotificacionDto(
        10L,
        "EMAIL",
        LocalDateTime.of(2026, 10, 12, 20, 50, 15),
        "Tu donación ha sido recibida",
        "Donación Confirmada",
        true
    );

    when(notificacionService.marcarComoLeida(eq(10L), any(JwtUserDto.class))).thenReturn(dtoLeida);

    mockMvc.perform(post("/api/notificaciones/10/leer")
            .header("Authorization", "Bearer " + crearToken(1L, "DONANTE")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(10))
        .andExpect(jsonPath("$.leida").value(true));

    verify(notificacionService).marcarComoLeida(eq(10L), any(JwtUserDto.class));
  }

  @Test
  @DisplayName("Security Path: POST /leer sin token -> 401 y de otro usuario -> 403")
  void marcarComoLeidaSeguridad() throws Exception {
    mockMvc.perform(post("/api/notificaciones/10/leer"))
        .andExpect(status().isUnauthorized());

    when(notificacionService.marcarComoLeida(eq(10L), any(JwtUserDto.class)))
        .thenThrow(new ResponseStatusException(HttpStatus.FORBIDDEN, "Prohibido"));

    mockMvc.perform(post("/api/notificaciones/10/leer")
            .header("Authorization", "Bearer " + crearToken(2L, "DONANTE")))
        .andExpect(status().isForbidden());
  }

  @Test
  @DisplayName("Failing Path: POST /api/notificaciones/{id}/leer con id inexistente devuelve 404")
  void marcarComoLeidaNoEncontrada() throws Exception {
    when(notificacionService.marcarComoLeida(eq(999L), any(JwtUserDto.class)))
        .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Notificación no encontrada"));

    mockMvc.perform(post("/api/notificaciones/999/leer")
            .header("Authorization", "Bearer " + crearToken(1L, "DONANTE")))
        .andExpect(status().isNotFound());

    verify(notificacionService).marcarComoLeida(eq(999L), any(JwtUserDto.class));
  }

  @Test
  @DisplayName("Happy Path y Seguridad: POST /usuario/{id}/leer-todas valida dueño")
  void marcarTodasComoLeidasExitosoYSeguridad() throws Exception {
    mockMvc.perform(post("/api/notificaciones/usuario/3/leer-todas"))
        .andExpect(status().isUnauthorized());

    mockMvc.perform(post("/api/notificaciones/usuario/3/leer-todas")
            .header("Authorization", "Bearer " + crearToken(5L, "DONANTE")))
        .andExpect(status().isForbidden());

    verify(notificacionService, never()).marcarTodasComoLeidas(3L);

    mockMvc.perform(post("/api/notificaciones/usuario/3/leer-todas")
            .header("Authorization", "Bearer " + crearToken(3L, "DONANTE")))
        .andExpect(status().isNoContent());

    verify(notificacionService).marcarTodasComoLeidas(3L);
  }
}

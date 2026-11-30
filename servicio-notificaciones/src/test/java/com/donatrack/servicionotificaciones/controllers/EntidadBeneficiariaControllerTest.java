package com.donatrack.servicionotificaciones.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionAsignacionRequest;
import com.donatrack.servicionotificaciones.service.interfaces.EntidadBeneficiariaService;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(EntidadBeneficiariaController.class)
public class EntidadBeneficiariaControllerTest {
  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper mapper;

  @MockitoBean
  private EntidadBeneficiariaService entidadBeneficiariaService;

  @Value("${jwt.secret}")
  private String jwtSecret;

  private String crearToken(Long id, String rol) {
    var key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
    return Jwts.builder()
        .claim("id", id)
        .claim("username", "test")
        .claim("rol", rol)
        .subject(id.toString())
        .signWith(key)
        .compact();
  }

  @Test
  @DisplayName("POST /entidad-beneficiaria/asignaciones rechaza sin token (401) y DONANTE (403)")
  void postEntidadBeneficiariaSeguridad() throws Exception {
    NotificacionAsignacionRequest asignacionRequest = new NotificacionAsignacionRequest();
    asignacionRequest.setIdUsuario(4402L);
    asignacionRequest.setEntidad("Fundacion Caritas");
    String json = this.mapper.writeValueAsString(asignacionRequest);

    this.mockMvc.perform(post("/api/notificaciones/entidad-beneficiaria/asignaciones")
            .contentType(MediaType.APPLICATION_JSON)
            .content(json))
        .andExpect(status().isUnauthorized());

    this.mockMvc.perform(post("/api/notificaciones/entidad-beneficiaria/asignaciones")
            .header("Authorization", "Bearer " + crearToken(3L, "DONANTE"))
            .contentType(MediaType.APPLICATION_JSON)
            .content(json))
        .andExpect(status().isForbidden());

    verify(entidadBeneficiariaService, never()).crearAsignacion(any());
  }

  @Test
  @DisplayName("POST /entidad-beneficiaria/asignaciones con ADMIN retorna 200 OK")
  void postEntidadBeneficiariaAsignaciones() throws Exception {
    NotificacionAsignacionRequest asignacionRequest = new NotificacionAsignacionRequest();
    asignacionRequest.setIdUsuario(4402L);
    asignacionRequest.setEntidad("Fundacion Caritas");

    this.mockMvc.perform(
            post("/api/notificaciones/entidad-beneficiaria/asignaciones")
                .header("Authorization", "Bearer " + crearToken(1L, "ADMIN"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(this.mapper.writeValueAsString(asignacionRequest)))
        .andExpect(status().isOk());

    verify(entidadBeneficiariaService).crearAsignacion(any(NotificacionAsignacionRequest.class));
  }
}

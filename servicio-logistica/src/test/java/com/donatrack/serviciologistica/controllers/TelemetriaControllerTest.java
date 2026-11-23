package com.donatrack.serviciologistica.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.donatrack.serviciologistica.dtos.coordenadas.SeguimientoDto;
import com.donatrack.serviciologistica.exceptions.AccesoDenegadoException;
import com.donatrack.serviciologistica.handlers.GlobalExceptionHandler;
import com.donatrack.serviciologistica.security.AdminAuthorizationInterceptor;
import com.donatrack.serviciologistica.security.UsuarioAutenticadoJwt;
import com.donatrack.serviciologistica.services.CoordenadaService;
import com.donatrack.serviciologistica.services.TelemetriaService;
import io.jsonwebtoken.Claims;
import java.time.LocalDateTime;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class TelemetriaControllerTest {

  private MockMvc mockMvc;

  @Mock
  private CoordenadaService coordenadaService;

  @Mock
  private TelemetriaService telemetriaService;

  @InjectMocks
  private TelemetriaController telemetriaController;

  @BeforeEach
  void setUp() {
    mockMvc = MockMvcBuilders.standaloneSetup(telemetriaController)
        .setControllerAdvice(new GlobalExceptionHandler())
        .addInterceptors(new AdminAuthorizationInterceptor())
        .build();
  }

  private Claims claimsConRolYId(String rol, Long id) {
    Claims claims = mock(Claims.class);
    when(claims.get("rol", String.class)).thenReturn(rol);
    if (id != null) {
      when(claims.get("id")).thenReturn(id);
    }
    return claims;
  }

  @Test
  @DisplayName("Happy Path: POST coordenada valida con ADMIN retorna 202 Accepted")
  void recibirCoordenada_ValidaAdmin_Retorna202() throws Exception {
    ObjectId camionId = new ObjectId("6520a0000000000000000001");

    mockMvc.perform(post("/api/telemetria/camiones/{id}/coordenadas", camionId)
            .requestAttr("jwtClaims", claimsConRolYId("ADMIN", null))
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"latitud\":-34.6037,\"longitud\":-58.3845}"))
        .andExpect(status().isAccepted());

    verify(coordenadaService).publicar(any());
  }

  @Test
  @DisplayName("Failing Path: POST coordenada con latitud fuera de rango retorna 400")
  void recibirCoordenada_LatitudFueraDeRango_Retorna400() throws Exception {
    ObjectId camionId = new ObjectId("6520a0000000000000000001");

    mockMvc.perform(post("/api/telemetria/camiones/{id}/coordenadas", camionId)
            .requestAttr("jwtClaims", claimsConRolYId("ADMIN", null))
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"latitud\":999,\"longitud\":-58.5}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.latitud").exists());

    verify(coordenadaService, never()).publicar(any());
  }

  @Test
  @DisplayName("Failing Path: POST coordenada vacia o longitud fuera de rango retorna 400")
  void recibirCoordenada_CuerpoVacioOLongitudInvalida_Retorna400() throws Exception {
    ObjectId camionId = new ObjectId("6520a0000000000000000001");

    mockMvc.perform(post("/api/telemetria/camiones/{id}/coordenadas", camionId)
            .requestAttr("jwtClaims", claimsConRolYId("ADMIN", null))
            .contentType(MediaType.APPLICATION_JSON)
            .content("{}"))
        .andExpect(status().isBadRequest());

    mockMvc.perform(post("/api/telemetria/camiones/{id}/coordenadas", camionId)
            .requestAttr("jwtClaims", claimsConRolYId("ADMIN", null))
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"latitud\":-34.6,\"longitud\":-200}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.longitud").exists());

    verify(coordenadaService, never()).publicar(any());
  }

  @Test
  @DisplayName("Happy Path: GET seguimiento con dueno retorna 200 OK")
  void getSeguimiento_Dueno_Retorna200() throws Exception {
    ObjectId camionId = new ObjectId("6520a0000000000000000001");
    SeguimientoDto dto = new SeguimientoDto(
        11L, camionId, "AB 123 CD", -34.6037, -58.3845, LocalDateTime.now());
    when(telemetriaService.getSeguimiento(eq(11L), eq(new UsuarioAutenticadoJwt(3L, "DONANTE"))))
        .thenReturn(dto);

    mockMvc.perform(get("/api/telemetria/seguimiento/11")
            .requestAttr("jwtClaims", claimsConRolYId("DONANTE", 3L)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.entregaId").value(11));
  }

  @Test
  @DisplayName("Failing Path: GET seguimiento de entrega ajena retorna 403 Forbidden")
  void getSeguimiento_EntregaAjena_Retorna403() throws Exception {
    when(telemetriaService.getSeguimiento(eq(11L), any()))
        .thenThrow(new AccesoDenegadoException("Acceso denegado"));

    mockMvc.perform(get("/api/telemetria/seguimiento/11")
            .requestAttr("jwtClaims", claimsConRolYId("ENTIDAD_BENEFICIARIA", 18L)))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.error").value("Acceso denegado"));
  }

  @Test
  @DisplayName("Failing Path: GET seguimiento sin jwtClaims retorna 403 Forbidden")
  void getSeguimiento_SinClaims_Retorna403() throws Exception {
    mockMvc.perform(get("/api/telemetria/seguimiento/11"))
        .andExpect(status().isForbidden());

    verify(telemetriaService, never()).getSeguimiento(any(), any());
  }
}

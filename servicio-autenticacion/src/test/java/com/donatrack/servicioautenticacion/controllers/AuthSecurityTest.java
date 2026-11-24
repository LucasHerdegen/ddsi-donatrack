package com.donatrack.servicioautenticacion.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.donatrack.servicioautenticacion.dtos.CambiarPasswordRequestDto;
import com.donatrack.servicioautenticacion.handlers.GlobalExceptionHandler;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class AuthSecurityTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @MockitoBean
  private ClientRegistrationRepository clientRegistrationRepository;

  @Test
  @DisplayName("Failing Path: PUT /api/auth/password sin header Authorization retorna 401")
  void cambiarPasswordSinTokenRetorna401EnCadenaDeSeguridad() throws Exception {
    CambiarPasswordRequestDto request =
        new CambiarPasswordRequestDto("tempCsv1", "NuevaClave2026");

    this.mockMvc.perform(put("/api/auth/password")
            .contentType(MediaType.APPLICATION_JSON)
            .content(this.objectMapper.writeValueAsString(request)))
        .andExpect(status().isUnauthorized());
  }

  @Test
  @DisplayName("Failing Path: PUT /api/auth/password con JWT invalido retorna 401")
  void cambiarPasswordConTokenInvalidoRetorna401EnCadenaDeSeguridad() throws Exception {
    CambiarPasswordRequestDto request =
        new CambiarPasswordRequestDto("tempCsv1", "NuevaClave2026");

    this.mockMvc.perform(put("/api/auth/password")
            .header("Authorization", "Bearer token.invalido.firma")
            .contentType(MediaType.APPLICATION_JSON)
            .content(this.objectMapper.writeValueAsString(request)))
        .andExpect(status().isUnauthorized());
  }

  @Test
  @DisplayName("H-07: GlobalExceptionHandler sanitiza errores 500 sin exponer clase ni detalle interno")
  void errorInternoNoExponeClaseJavaNiDetalle() {
    GlobalExceptionHandler handler = new GlobalExceptionHandler();
    ProblemDetail detalle = handler.handleAllOtherExceptions(
        new IllegalStateException("Detalle interno sensible de BD"));

    assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), detalle.getStatus());
    assertNotNull(detalle.getDetail());
    assertFalse(detalle.getDetail().contains("IllegalStateException"));
    assertFalse(detalle.getDetail().contains("Detalle interno sensible"));
  }
}

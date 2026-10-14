package com.donatrack.servicioautenticacion.controllers;

import com.donatrack.servicioautenticacion.dtos.AuthDto;
import com.donatrack.servicioautenticacion.dtos.RefreshTokenRequestDto;
import com.donatrack.servicioautenticacion.handlers.GlobalExceptionHandler;
import com.donatrack.servicioautenticacion.services.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest
{
  @Mock
  private AuthService authService;

  @InjectMocks
  private AuthController authController;

  private MockMvc mockMvc;
  private ObjectMapper objectMapper;

  @BeforeEach
  void setUp()
  {
    this.mockMvc = MockMvcBuilders.standaloneSetup(this.authController)
        .setControllerAdvice(new GlobalExceptionHandler())
        .build();
    this.objectMapper = new ObjectMapper();
  }

  @Test
  void refreshExitosoRetornaHttp200YTokens() throws Exception
  {
    RefreshTokenRequestDto request = new RefreshTokenRequestDto("valid-refresh-token");
    AuthDto authDto = new AuthDto("new-access-token", "new-refresh-token", "Bearer", 3600L);

    when(this.authService.refreshToken(any(RefreshTokenRequestDto.class))).thenReturn(authDto);

    this.mockMvc.perform(post("/api/auth/refresh")
            .contentType(MediaType.APPLICATION_JSON)
            .content(this.objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.token").value("new-access-token"))
        .andExpect(jsonPath("$.refreshToken").value("new-refresh-token"))
        .andExpect(jsonPath("$.tokenType").value("Bearer"))
        .andExpect(jsonPath("$.expiresIn").value(3600L));

    verify(this.authService).refreshToken(any(RefreshTokenRequestDto.class));
  }

  @Test
  void refreshConTokenVacioRetornaHttp400BadRequest() throws Exception
  {
    RefreshTokenRequestDto request = new RefreshTokenRequestDto("");

    this.mockMvc.perform(post("/api/auth/refresh")
            .contentType(MediaType.APPLICATION_JSON)
            .content(this.objectMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.detail").value("Error de validacion en los campos enviados"))
        .andExpect(jsonPath("$.errores.refreshToken").exists());
  }

  @Test
  void refreshConTokenNuloRetornaHttp400BadRequest() throws Exception
  {
    RefreshTokenRequestDto request = new RefreshTokenRequestDto(null);

    this.mockMvc.perform(post("/api/auth/refresh")
            .contentType(MediaType.APPLICATION_JSON)
            .content(this.objectMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.detail").value("Error de validacion en los campos enviados"))
        .andExpect(jsonPath("$.errores.refreshToken").exists());
  }

  @Test
  void refreshConTokenInvalidoRetornaHttp401Unauthorized() throws Exception
  {
    RefreshTokenRequestDto request = new RefreshTokenRequestDto("invalid-token");

    when(this.authService.refreshToken(any(RefreshTokenRequestDto.class)))
        .thenThrow(new BadCredentialsException("Credenciales invalidas"));

    this.mockMvc.perform(post("/api/auth/refresh")
            .contentType(MediaType.APPLICATION_JSON)
            .content(this.objectMapper.writeValueAsString(request)))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.detail").value("Credenciales invalidas"));
  }

  @Test
  void refreshConJwtInvalidoOExpiradoRetornaHttp401Unauthorized() throws Exception
  {
    RefreshTokenRequestDto request = new RefreshTokenRequestDto("expired-token");

    when(this.authService.refreshToken(any(RefreshTokenRequestDto.class)))
        .thenThrow(new ExpiredJwtException(null, null, "JWT expired"));

    this.mockMvc.perform(post("/api/auth/refresh")
            .contentType(MediaType.APPLICATION_JSON)
            .content(this.objectMapper.writeValueAsString(request)))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.detail").value("Token JWT invalido o expirado"));
  }
}

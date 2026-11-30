package com.donatrack.servicioautenticacion.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.donatrack.servicioautenticacion.domain.Rol;
import com.donatrack.servicioautenticacion.domain.Usuario;
import com.donatrack.servicioautenticacion.dtos.AuthDto;
import com.donatrack.servicioautenticacion.dtos.CambiarPasswordRequestDto;
import com.donatrack.servicioautenticacion.dtos.RefreshTokenRequestDto;
import com.donatrack.servicioautenticacion.dtos.UsuarioPostDto;
import com.donatrack.servicioautenticacion.handlers.GlobalExceptionHandler;
import com.donatrack.servicioautenticacion.services.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {
  @Mock
  private AuthService authService;

  @InjectMocks
  private AuthController authController;

  private MockMvc mockMvc;
  private ObjectMapper objectMapper;

  @BeforeEach
  void setUp() {
    SecurityContextHolder.clearContext();
    this.mockMvc = MockMvcBuilders.standaloneSetup(this.authController)
        .setControllerAdvice(new GlobalExceptionHandler())
        .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
        .build();
    this.objectMapper = new ObjectMapper();
  }

  @AfterEach
  void tearDown() {
    SecurityContextHolder.clearContext();
  }

  private void autenticarComo(Rol rol) {
    Usuario usuario = new Usuario("user_" + rol.name(), rol.name() + "@donatrack.org", "pass", rol);
    usuario.setId(1L);
    UsernamePasswordAuthenticationToken auth =
        new UsernamePasswordAuthenticationToken(usuario, null, usuario.getAuthorities());
    SecurityContextHolder.getContext().setAuthentication(auth);
  }

  @Test
  @DisplayName("Happy Path: POST /api/auth/register publico permite registrar DONANTE")
  void registerDonantePublicoRetorna200() throws Exception {
    UsuarioPostDto request = new UsuarioPostDto(
        "nuevo.donante", "nuevo@mail.com", "password123", Rol.DONANTE);
    AuthDto authDto = new AuthDto("access-token", "refresh-token", "Bearer", 3600L);

    when(this.authService.register(any(UsuarioPostDto.class))).thenReturn(authDto);

    this.mockMvc.perform(post("/api/auth/register")
            .contentType(MediaType.APPLICATION_JSON)
            .content(this.objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.token").value("access-token"));

    verify(this.authService).register(any(UsuarioPostDto.class));
  }

  @Test
  @DisplayName("Happy Path: POST /api/auth/register permite a ADMIN registrar un CHOFER")
  void registerChoferPorAdminRetorna200() throws Exception {
    autenticarComo(Rol.ADMIN);
    UsuarioPostDto request = new UsuarioPostDto(
        "carlos.chofer", "carlos@donatrack.org", "password123", Rol.CHOFER);
    AuthDto authDto = new AuthDto("chofer-token", "chofer-refresh", "Bearer", 3600L);

    when(this.authService.register(any(UsuarioPostDto.class))).thenReturn(authDto);

    this.mockMvc.perform(post("/api/auth/register")
            .contentType(MediaType.APPLICATION_JSON)
            .content(this.objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.token").value("chofer-token"));

    verify(this.authService).register(any(UsuarioPostDto.class));
  }

  @Test
  @DisplayName("Failing Path: POST /api/auth/register de CHOFER sin autenticacion retorna 401")
  void registerChoferAnonimoRetorna401() throws Exception {
    UsuarioPostDto request = new UsuarioPostDto(
        "carlos.chofer", "carlos@donatrack.org", "password123", Rol.CHOFER);

    this.mockMvc.perform(post("/api/auth/register")
            .contentType(MediaType.APPLICATION_JSON)
            .content(this.objectMapper.writeValueAsString(request)))
        .andExpect(status().isUnauthorized());

    verify(this.authService, never()).register(any(UsuarioPostDto.class));
  }

  @Test
  @DisplayName("Failing Path: POST /api/auth/register de CHOFER con rol DONANTE retorna 403")
  void registerChoferPorDonanteRetorna403() throws Exception {
    autenticarComo(Rol.DONANTE);
    UsuarioPostDto request = new UsuarioPostDto(
        "carlos.chofer", "carlos@donatrack.org", "password123", Rol.CHOFER);

    this.mockMvc.perform(post("/api/auth/register")
            .contentType(MediaType.APPLICATION_JSON)
            .content(this.objectMapper.writeValueAsString(request)))
        .andExpect(status().isForbidden());

    verify(this.authService, never()).register(any(UsuarioPostDto.class));
  }

  @Test
  @DisplayName("Failing Path: POST /api/auth/register de CHOFER con rol CHOFER retorna 403")
  void registerChoferPorOtroChoferRetorna403() throws Exception {
    autenticarComo(Rol.CHOFER);
    UsuarioPostDto request = new UsuarioPostDto(
        "otro.chofer", "otro@donatrack.org", "password123", Rol.CHOFER);

    this.mockMvc.perform(post("/api/auth/register")
            .contentType(MediaType.APPLICATION_JSON)
            .content(this.objectMapper.writeValueAsString(request)))
        .andExpect(status().isForbidden());

    verify(this.authService, never()).register(any(UsuarioPostDto.class));
  }

  @Test
  @DisplayName("Failing Path: POST /api/auth/register de ADMIN sin autenticacion retorna 401")
  void registerAdminAnonimoRetorna401() throws Exception {
    UsuarioPostDto request = new UsuarioPostDto(
        "otro.admin", "admin2@donatrack.org", "password123", Rol.ADMIN);

    this.mockMvc.perform(post("/api/auth/register")
            .contentType(MediaType.APPLICATION_JSON)
            .content(this.objectMapper.writeValueAsString(request)))
        .andExpect(status().isUnauthorized());

    verify(this.authService, never()).register(any(UsuarioPostDto.class));
  }

  @Test
  @DisplayName("Failing Path: POST /api/auth/register de ADMIN por DONANTE retorna 403")
  void registerAdminPorDonanteRetorna403() throws Exception {
    autenticarComo(Rol.DONANTE);
    UsuarioPostDto request = new UsuarioPostDto(
        "otro.admin", "admin2@donatrack.org", "password123", Rol.ADMIN);

    this.mockMvc.perform(post("/api/auth/register")
            .contentType(MediaType.APPLICATION_JSON)
            .content(this.objectMapper.writeValueAsString(request)))
        .andExpect(status().isForbidden());

    verify(this.authService, never()).register(any(UsuarioPostDto.class));
  }

  @Test
  void refreshExitosoRetornaHttp200YTokens() throws Exception {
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
  void refreshConTokenVacioRetornaHttp400BadRequest() throws Exception {
    RefreshTokenRequestDto request = new RefreshTokenRequestDto("");

    this.mockMvc.perform(post("/api/auth/refresh")
            .contentType(MediaType.APPLICATION_JSON)
            .content(this.objectMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.detail").value("Error de validacion en los campos enviados"))
        .andExpect(jsonPath("$.errores.refreshToken").exists());
  }

  @Test
  void refreshConTokenNuloRetornaHttp400BadRequest() throws Exception {
    RefreshTokenRequestDto request = new RefreshTokenRequestDto(null);

    this.mockMvc.perform(post("/api/auth/refresh")
            .contentType(MediaType.APPLICATION_JSON)
            .content(this.objectMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.detail").value("Error de validacion en los campos enviados"))
        .andExpect(jsonPath("$.errores.refreshToken").exists());
  }

  @Test
  void refreshConTokenInvalidoRetornaHttp401Unauthorized() throws Exception {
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
  void refreshConJwtInvalidoOExpiradoRetornaHttp401Unauthorized() throws Exception {
    RefreshTokenRequestDto request = new RefreshTokenRequestDto("expired-token");

    when(this.authService.refreshToken(any(RefreshTokenRequestDto.class)))
        .thenThrow(new ExpiredJwtException(null, null, "JWT expired"));

    this.mockMvc.perform(post("/api/auth/refresh")
            .contentType(MediaType.APPLICATION_JSON)
            .content(this.objectMapper.writeValueAsString(request)))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.detail").value("Token JWT invalido o expirado"));
  }

  @Test
  @DisplayName("Happy Path: PUT /api/auth/password autenticado retorna 200 y nuevos tokens")
  void cambiarPasswordAutenticadoRetorna200YNuevosTokens() throws Exception {
    autenticarComo(Rol.DONANTE);
    CambiarPasswordRequestDto request =
        new CambiarPasswordRequestDto("tempCsv1", "NuevaClave2026");
    AuthDto authDto = new AuthDto("renewed-access", "renewed-refresh", "Bearer", 3600L);

    when(this.authService.cambiarPassword(eq(1L), any(CambiarPasswordRequestDto.class)))
        .thenReturn(authDto);

    this.mockMvc.perform(put("/api/auth/password")
            .contentType(MediaType.APPLICATION_JSON)
            .content(this.objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.token").value("renewed-access"))
        .andExpect(jsonPath("$.refreshToken").value("renewed-refresh"))
        .andExpect(jsonPath("$.tokenType").value("Bearer"))
        .andExpect(jsonPath("$.expiresIn").value(3600L));

    verify(this.authService).cambiarPassword(eq(1L), any(CambiarPasswordRequestDto.class));
  }

  @Test
  @DisplayName("Failing Path: PUT /api/auth/password sin autenticacion retorna 401")
  void cambiarPasswordSinAutenticacionRetorna401() throws Exception {
    CambiarPasswordRequestDto request =
        new CambiarPasswordRequestDto("tempCsv1", "NuevaClave2026");

    this.mockMvc.perform(put("/api/auth/password")
            .contentType(MediaType.APPLICATION_JSON)
            .content(this.objectMapper.writeValueAsString(request)))
        .andExpect(status().isUnauthorized());

    verify(this.authService, never())
        .cambiarPassword(any(), any(CambiarPasswordRequestDto.class));
  }

  @Test
  @DisplayName("Failing Path: PUT /api/auth/password con nueva contraseña corta retorna 400")
  void cambiarPasswordConNuevaPasswordCortaRetorna400() throws Exception {
    autenticarComo(Rol.DONANTE);
    CambiarPasswordRequestDto request = new CambiarPasswordRequestDto("tempCsv1", "corta");

    this.mockMvc.perform(put("/api/auth/password")
            .contentType(MediaType.APPLICATION_JSON)
            .content(this.objectMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errores.nuevaPassword").exists());

    verify(this.authService, never())
        .cambiarPassword(any(), any(CambiarPasswordRequestDto.class));
  }

  @Test
  @DisplayName("Failing Path: PUT /api/auth/password con contraseña actual vacia retorna 400")
  void cambiarPasswordConPasswordActualVaciaRetorna400() throws Exception {
    autenticarComo(Rol.DONANTE);
    CambiarPasswordRequestDto request = new CambiarPasswordRequestDto("   ", "NuevaClave2026");

    this.mockMvc.perform(put("/api/auth/password")
            .contentType(MediaType.APPLICATION_JSON)
            .content(this.objectMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errores.passwordActual").exists());

    verify(this.authService, never())
        .cambiarPassword(any(), any(CambiarPasswordRequestDto.class));
  }

  @Test
  @DisplayName("Failing Path: PUT /api/auth/password con regla de negocio incumplida retorna 400")
  void cambiarPasswordConErrorDeNegocioRetorna400ConDetalle() throws Exception {
    autenticarComo(Rol.DONANTE);
    CambiarPasswordRequestDto request =
        new CambiarPasswordRequestDto("claveIncorrecta", "NuevaClave2026");

    when(this.authService.cambiarPassword(eq(1L), any(CambiarPasswordRequestDto.class)))
        .thenThrow(new IllegalArgumentException("La contraseña actual es incorrecta"));

    this.mockMvc.perform(put("/api/auth/password")
            .contentType(MediaType.APPLICATION_JSON)
            .content(this.objectMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.detail").value("La contraseña actual es incorrecta"));
  }
}

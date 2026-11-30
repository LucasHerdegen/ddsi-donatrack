package com.donatrack.servicioautenticacion.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.donatrack.servicioautenticacion.domain.Rol;
import com.donatrack.servicioautenticacion.domain.Usuario;
import com.donatrack.servicioautenticacion.dtos.AuthDto;
import com.donatrack.servicioautenticacion.dtos.CambiarPasswordRequestDto;
import com.donatrack.servicioautenticacion.dtos.RefreshTokenRequestDto;
import com.donatrack.servicioautenticacion.dtos.SocialLoginDto;
import com.donatrack.servicioautenticacion.dtos.UsuarioPostDto;
import com.donatrack.servicioautenticacion.events.UsuarioRegistradoEvent;
import com.donatrack.servicioautenticacion.repositories.UsuariosRepository;
import com.donatrack.servicioautenticacion.services.implem.AuthServiceImplem;
import io.jsonwebtoken.JwtException;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
  @Mock
  private UsuariosRepository usuariosRepository;

  @Mock
  private PasswordEncoder passwordEncoder;

  @Mock
  private JwtService jwtService;

  @Mock
  private AuthenticationManager authenticationManager;

  @Mock
  private ApplicationEventPublisher applicationEventPublisher;

  @InjectMocks
  private AuthServiceImplem authService;

  private Usuario usuario;

  @BeforeEach
  void setUp() {
    this.usuario = new Usuario("testuser", "test@example.com", "encoded-pass", Rol.DONANTE);
    this.usuario.setId(1L);
    this.usuario.setCuentaBloqueada(false);
  }

  @Test
  @DisplayName("Happy Path: register con rol CHOFER persiste rol, emite JWT y publica evento")
  void registerChoferEmiteTokenYPublicaEvento() {
    UsuarioPostDto dto = new UsuarioPostDto(
        "carlos.chofer", "carlos.chofer@donatrack.org", "password123", Rol.CHOFER);

    when(this.usuariosRepository.existsUsuarioByEmail(dto.email())).thenReturn(false);
    when(this.usuariosRepository.existsUsuarioByUsername(dto.username())).thenReturn(false);
    when(this.passwordEncoder.encode(dto.password())).thenReturn("encoded-pass");
    when(this.usuariosRepository.save(any(Usuario.class))).thenAnswer(inv -> {
      Usuario saved = inv.getArgument(0);
      saved.setId(21L);
      return saved;
    });
    when(this.jwtService.generateToken(any(), any(Usuario.class))).thenReturn("chofer-jwt");
    when(this.jwtService.generateRefreshToken(any(Usuario.class))).thenReturn("chofer-refresh");
    when(this.jwtService.getJwtExpiration()).thenReturn(3600L);

    AuthDto resultado = this.authService.register(dto);

    assertThat(resultado.token()).isEqualTo("chofer-jwt");
    assertThat(resultado.refreshToken()).isEqualTo("chofer-refresh");

    @SuppressWarnings("unchecked")
    ArgumentCaptor<Map<String, Object>> claimsCaptor = ArgumentCaptor.forClass(Map.class);
    verify(this.jwtService).generateToken(claimsCaptor.capture(), any(Usuario.class));
    assertThat(claimsCaptor.getValue().get("rol")).isEqualTo(Rol.CHOFER);

    ArgumentCaptor<UsuarioRegistradoEvent> eventCaptor =
        ArgumentCaptor.forClass(UsuarioRegistradoEvent.class);
    verify(this.applicationEventPublisher).publishEvent(eventCaptor.capture());
    assertThat(eventCaptor.getValue().rol()).isEqualTo("CHOFER");
  }

  @Test
  void refreshTokenExitosoRetornaNuevosTokens() {
    RefreshTokenRequestDto request = new RefreshTokenRequestDto("valid-refresh-token");

    when(this.jwtService.isRefreshToken("valid-refresh-token")).thenReturn(true);
    when(this.jwtService.extractUsername("valid-refresh-token")).thenReturn("testuser");
    when(this.usuariosRepository.findByUsername("testuser")).thenReturn(Optional.of(this.usuario));
    when(this.jwtService.generateToken(any(), eq(this.usuario))).thenReturn("new-access-token");
    when(this.jwtService.generateRefreshToken(this.usuario)).thenReturn("new-refresh-token");
    when(this.jwtService.getJwtExpiration()).thenReturn(3600L);

    AuthDto resultado = this.authService.refreshToken(request);

    assertThat(resultado).isNotNull();
    assertThat(resultado.token()).isEqualTo("new-access-token");
    assertThat(resultado.refreshToken()).isEqualTo("new-refresh-token");
    assertThat(resultado.tokenType()).isEqualTo("Bearer");
    assertThat(resultado.expiresIn()).isEqualTo(3600L);

    verify(this.jwtService).generateToken(any(), eq(this.usuario));
    verify(this.jwtService).generateRefreshToken(this.usuario);
  }

  @Test
  void refreshTokenInvalidoLanzaBadCredentialsException() {
    RefreshTokenRequestDto request = new RefreshTokenRequestDto("invalid-token");

    when(this.jwtService.isRefreshToken("invalid-token")).thenReturn(false);

    assertThatThrownBy(() -> this.authService.refreshToken(request))
        .isInstanceOf(BadCredentialsException.class)
        .hasMessageContaining("valido");
  }

  @Test
  void refreshTokenExpiradoOLanzaJwtException() {
    RefreshTokenRequestDto request = new RefreshTokenRequestDto("expired-token");

    when(this.jwtService.isRefreshToken("expired-token"))
        .thenThrow(new JwtException("Token expired"));

    assertThatThrownBy(() -> this.authService.refreshToken(request))
        .isInstanceOf(JwtException.class)
        .hasMessage("Token expired");
  }

  @Test
  void refreshTokenUsuarioNoExisteLanzaBadCredentialsException() {
    RefreshTokenRequestDto request = new RefreshTokenRequestDto("valid-token-unknown-user");

    when(this.jwtService.isRefreshToken("valid-token-unknown-user")).thenReturn(true);
    when(this.jwtService.extractUsername("valid-token-unknown-user")).thenReturn("unknown");
    when(this.usuariosRepository.findByUsername("unknown")).thenReturn(Optional.empty());

    assertThatThrownBy(() -> this.authService.refreshToken(request))
        .isInstanceOf(BadCredentialsException.class)
        .hasMessageContaining("Usuario no encontrado");
  }

  @Test
  void refreshTokenUsuarioBloqueadoLanzaBadCredentialsException() {
    RefreshTokenRequestDto request = new RefreshTokenRequestDto("valid-token-blocked-user");
    this.usuario.setCuentaBloqueada(true);

    when(this.jwtService.isRefreshToken("valid-token-blocked-user")).thenReturn(true);
    when(this.jwtService.extractUsername("valid-token-blocked-user")).thenReturn("testuser");
    when(this.usuariosRepository.findByUsername("testuser")).thenReturn(Optional.of(this.usuario));

    assertThatThrownBy(() -> this.authService.refreshToken(request))
        .isInstanceOf(BadCredentialsException.class)
        .hasMessageContaining("bloqueada");
  }

  @Test
  @DisplayName("Happy Path: cambiarPassword valida clave actual, guarda nuevo hash y renueva JWT")
  void cambiarPasswordExitosoCodificaGuardaYRetornaNuevosTokens() {
    CambiarPasswordRequestDto request =
        new CambiarPasswordRequestDto("tempCsv1", "MiNuevaClave2026");

    when(this.usuariosRepository.findById(1L)).thenReturn(Optional.of(this.usuario));
    when(this.passwordEncoder.matches("tempCsv1", "encoded-pass")).thenReturn(true);
    when(this.passwordEncoder.encode("MiNuevaClave2026")).thenReturn("new-encoded-pass");
    when(this.jwtService.generateToken(any(), eq(this.usuario))).thenReturn("fresh-access");
    when(this.jwtService.generateRefreshToken(this.usuario)).thenReturn("fresh-refresh");
    when(this.jwtService.getJwtExpiration()).thenReturn(3600L);

    AuthDto resultado = this.authService.cambiarPassword(1L, request);

    assertThat(resultado.token()).isEqualTo("fresh-access");
    assertThat(resultado.refreshToken()).isEqualTo("fresh-refresh");
    assertThat(resultado.tokenType()).isEqualTo("Bearer");
    assertThat(resultado.expiresIn()).isEqualTo(3600L);
    assertThat(this.usuario.getPassword()).isEqualTo("new-encoded-pass");

    verify(this.usuariosRepository).save(this.usuario);
    verify(this.jwtService).generateToken(any(), eq(this.usuario));
    verify(this.jwtService).generateRefreshToken(this.usuario);
  }

  @Test
  @DisplayName("Failing Path: cambiarPassword con clave actual incorrecta lanza error y no guarda")
  void cambiarPasswordConClaveActualIncorrectaLanzaErrorYNoGuarda() {
    CambiarPasswordRequestDto request =
        new CambiarPasswordRequestDto("claveErronea", "MiNuevaClave2026");

    when(this.usuariosRepository.findById(1L)).thenReturn(Optional.of(this.usuario));
    when(this.passwordEncoder.matches("claveErronea", "encoded-pass")).thenReturn(false);

    assertThatThrownBy(() -> this.authService.cambiarPassword(1L, request))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("actual es incorrecta");

    verify(this.usuariosRepository, never()).save(any(Usuario.class));
  }

  @Test
  @DisplayName("Failing Path: cambiarPassword con nueva clave igual a la actual lanza error")
  void cambiarPasswordConNuevaIgualALaActualLanzaErrorYNoGuarda() {
    CambiarPasswordRequestDto request =
        new CambiarPasswordRequestDto("ClaveIgual123", "ClaveIgual123");

    when(this.usuariosRepository.findById(1L)).thenReturn(Optional.of(this.usuario));
    when(this.passwordEncoder.matches("ClaveIgual123", "encoded-pass")).thenReturn(true);

    assertThatThrownBy(() -> this.authService.cambiarPassword(1L, request))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("distinta a la actual");

    verify(this.usuariosRepository, never()).save(any(Usuario.class));
  }

  @Test
  @DisplayName("Failing Path: cambiarPassword en cuenta OAuth2 sin clave local lanza error")
  void cambiarPasswordCuentaOAuthSinPasswordLocalLanzaErrorYNoGuarda() {
    this.usuario.setPassword(null);
    CambiarPasswordRequestDto request =
        new CambiarPasswordRequestDto("cualquier1", "MiNuevaClave2026");

    when(this.usuariosRepository.findById(1L)).thenReturn(Optional.of(this.usuario));

    assertThatThrownBy(() -> this.authService.cambiarPassword(1L, request))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("inicio de sesión externo");

    verify(this.usuariosRepository, never()).save(any(Usuario.class));
  }

  @Test
  @DisplayName("Failing Path: cambiarPassword con usuario inexistente lanza BadCredentials")
  void cambiarPasswordUsuarioNoEncontradoLanzaBadCredentials() {
    CambiarPasswordRequestDto request =
        new CambiarPasswordRequestDto("tempCsv1", "MiNuevaClave2026");

    when(this.usuariosRepository.findById(99L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> this.authService.cambiarPassword(99L, request))
        .isInstanceOf(BadCredentialsException.class)
        .hasMessageContaining("Usuario no encontrado");

    verify(this.usuariosRepository, never()).save(any(Usuario.class));
  }

  @Test
  @DisplayName("Failing Path: cambiarPassword con cuenta bloqueada lanza BadCredentials")
  void cambiarPasswordCuentaBloqueadaLanzaBadCredentials() {
    this.usuario.setCuentaBloqueada(true);
    CambiarPasswordRequestDto request =
        new CambiarPasswordRequestDto("tempCsv1", "MiNuevaClave2026");

    when(this.usuariosRepository.findById(1L)).thenReturn(Optional.of(this.usuario));

    assertThatThrownBy(() -> this.authService.cambiarPassword(1L, request))
        .isInstanceOf(BadCredentialsException.class)
        .hasMessageContaining("bloqueada");

    verify(this.usuariosRepository, never()).save(any(Usuario.class));
  }

  @Test
  @DisplayName("Happy Path: registrarDesdeImportacion guarda con BCrypt sin emitir JWT")
  void registrarDesdeImportacionGuardaUsuarioYPublicaEventoSinJwt() {
    UsuarioPostDto dto = new UsuarioPostDto(
        "nuevo@donatrack.org", "nuevo@donatrack.org", "ab12cd34", Rol.DONANTE);

    when(this.usuariosRepository.findByEmail(dto.email())).thenReturn(Optional.empty());
    when(this.usuariosRepository.findByUsername(dto.username())).thenReturn(Optional.empty());
    when(this.usuariosRepository.save(any(Usuario.class))).thenAnswer(inv -> {
      Usuario saved = inv.getArgument(0);
      saved.setId(50L);
      return saved;
    });

    this.authService.registrarDesdeImportacion(dto);

    ArgumentCaptor<Usuario> userCaptor = ArgumentCaptor.forClass(Usuario.class);
    verify(this.usuariosRepository).save(userCaptor.capture());
    BCryptPasswordEncoder standardMatcher = new BCryptPasswordEncoder();
    assertThat(standardMatcher.matches("ab12cd34", userCaptor.getValue().getPassword())).isTrue();

    verify(this.jwtService, never()).generateToken(any(), any(Usuario.class));
    verify(this.jwtService, never()).generateRefreshToken(any(Usuario.class));

    ArgumentCaptor<UsuarioRegistradoEvent> eventCaptor =
        ArgumentCaptor.forClass(UsuarioRegistradoEvent.class);
    verify(this.applicationEventPublisher).publishEvent(eventCaptor.capture());
    assertThat(eventCaptor.getValue().id()).isEqualTo(50L);
    assertThat(eventCaptor.getValue().email()).isEqualTo("nuevo@donatrack.org");
  }

  @Test
  @DisplayName("Idempotencia: registrarDesdeImportacion con email existente reemite evento sin sobrescribir clave")
  void registrarDesdeImportacionConUsuarioExistenteEsIdempotente() {
    UsuarioPostDto dto = new UsuarioPostDto(
        "test@example.com", "test@example.com", "otraclave", Rol.DONANTE);

    when(this.usuariosRepository.findByEmail(dto.email())).thenReturn(Optional.of(this.usuario));

    this.authService.registrarDesdeImportacion(dto);

    verify(this.usuariosRepository, never()).save(any(Usuario.class));
    ArgumentCaptor<UsuarioRegistradoEvent> eventCaptor =
        ArgumentCaptor.forClass(UsuarioRegistradoEvent.class);
    verify(this.applicationEventPublisher).publishEvent(eventCaptor.capture());
    assertThat(eventCaptor.getValue().id()).isEqualTo(1L);
    assertThat(eventCaptor.getValue().email()).isEqualTo("test@example.com");
  }

  @Test
  @DisplayName("Happy Path: socialLogin con usuario nuevo lo guarda como DONANTE y publica evento")
  void socialLoginUsuarioNuevoGuardaYPublicaUsuarioRegistradoEvent() {
    AuthServiceImplem serviceConStub = crearAuthServiceConSocialStub(
        "social.nuevo@example.com", "social.nuevo");
    SocialLoginDto dto = new SocialLoginDto("GOOGLE", "fake-google-token");

    when(this.usuariosRepository.findByEmail("social.nuevo@example.com"))
        .thenReturn(Optional.empty());
    when(this.usuariosRepository.findByUsername("social.nuevo")).thenReturn(Optional.empty());
    when(this.usuariosRepository.save(any(Usuario.class))).thenAnswer(inv -> {
      Usuario saved = inv.getArgument(0);
      saved.setId(77L);
      return saved;
    });
    when(this.jwtService.generateToken(any(), any(Usuario.class))).thenReturn("social-jwt");
    when(this.jwtService.generateRefreshToken(any(Usuario.class))).thenReturn("social-refresh");
    when(this.jwtService.getJwtExpiration()).thenReturn(3600L);

    AuthDto resultado = serviceConStub.socialLogin(dto);

    assertThat(resultado.token()).isEqualTo("social-jwt");
    assertThat(resultado.refreshToken()).isEqualTo("social-refresh");

    ArgumentCaptor<UsuarioRegistradoEvent> eventCaptor =
        ArgumentCaptor.forClass(UsuarioRegistradoEvent.class);
    verify(this.applicationEventPublisher).publishEvent(eventCaptor.capture());
    assertThat(eventCaptor.getValue().id()).isEqualTo(77L);
    assertThat(eventCaptor.getValue().email()).isEqualTo("social.nuevo@example.com");
    assertThat(eventCaptor.getValue().rol()).isEqualTo("DONANTE");
  }

  @Test
  @DisplayName("Idempotencia: socialLogin con usuario existente no duplica ni republica evento")
  void socialLoginUsuarioExistenteNoPublicaEvento() {
    AuthServiceImplem serviceConStub = crearAuthServiceConSocialStub(
        "test@example.com", "testuser");
    SocialLoginDto dto = new SocialLoginDto("GITHUB", "fake-github-token");

    when(this.usuariosRepository.findByEmail("test@example.com"))
        .thenReturn(Optional.of(this.usuario));
    when(this.jwtService.generateToken(any(), eq(this.usuario))).thenReturn("social-jwt");
    when(this.jwtService.generateRefreshToken(this.usuario)).thenReturn("social-refresh");
    when(this.jwtService.getJwtExpiration()).thenReturn(3600L);

    AuthDto resultado = serviceConStub.socialLogin(dto);

    assertThat(resultado.token()).isEqualTo("social-jwt");
    verify(this.usuariosRepository, never()).save(any(Usuario.class));
    verify(this.applicationEventPublisher, never()).publishEvent(any());
  }

  @Test
  @DisplayName("Failing Path: socialLogin con proveedor no soportado lanza error y no publica")
  void socialLoginProveedorNoSoportadoLanzaExcepcion() {
    SocialLoginDto dto = new SocialLoginDto("TWITTER", "token");

    assertThatThrownBy(() -> this.authService.socialLogin(dto))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("Proveedor OAuth2 no soportado");

    verify(this.usuariosRepository, never()).save(any(Usuario.class));
    verify(this.applicationEventPublisher, never()).publishEvent(any());
  }

  private AuthServiceImplem crearAuthServiceConSocialStub(String email, String username) {
    return new AuthServiceImplem(
        this.usuariosRepository,
        this.passwordEncoder,
        this.jwtService,
        this.authenticationManager,
        this.applicationEventPublisher) {
      @Override
      protected SocialUserInfo resolverUsuarioSocial(SocialLoginDto dto) {
        return new SocialUserInfo(email, username);
      }
    };
  }
}

package com.donatrack.servicioautenticacion.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.donatrack.servicioautenticacion.domain.Rol;
import com.donatrack.servicioautenticacion.domain.Usuario;
import com.donatrack.servicioautenticacion.dtos.AuthDto;
import com.donatrack.servicioautenticacion.dtos.RefreshTokenRequestDto;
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
}

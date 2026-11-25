package com.donatrack.servicioautenticacion.authentication;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.donatrack.servicioautenticacion.domain.Rol;
import com.donatrack.servicioautenticacion.domain.Usuario;
import com.donatrack.servicioautenticacion.events.UsuarioRegistradoEvent;
import com.donatrack.servicioautenticacion.repositories.UsuariosRepository;
import com.donatrack.servicioautenticacion.services.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class OAuth2AuthenticationSuccessHandlerTest {

  @Mock
  private UsuariosRepository usuariosRepository;

  @Mock
  private JwtService jwtService;

  @Mock
  private ApplicationEventPublisher applicationEventPublisher;

  private OAuth2AuthenticationSuccessHandler handler;

  @BeforeEach
  void setUp() {
    this.handler = new OAuth2AuthenticationSuccessHandler(
        this.usuariosRepository, this.jwtService, this.applicationEventPublisher);
    ReflectionTestUtils.setField(this.handler, "frontendBaseUrl", "http://localhost:8085");
  }

  @Test
  @DisplayName("Happy Path: OAuth2 usuario nuevo persiste DONANTE y publica evento")
  void onAuthenticationSuccessUsuarioNuevoPublicaEvento() throws Exception {
    OAuth2User oauth2User = mock(OAuth2User.class);
    when(oauth2User.getAttribute("email")).thenReturn("nuevo.oauth@example.com");
    when(oauth2User.getAttribute("name")).thenReturn("Nuevo OAuth");

    Authentication authentication = mock(Authentication.class);
    when(authentication.getPrincipal()).thenReturn(oauth2User);

    HttpServletRequest request = mock(HttpServletRequest.class);
    HttpServletResponse response = mock(HttpServletResponse.class);

    when(this.usuariosRepository.findByEmail("nuevo.oauth@example.com"))
        .thenReturn(Optional.empty());
    when(this.usuariosRepository.findByUsername("Nuevo OAuth")).thenReturn(Optional.empty());
    when(this.usuariosRepository.save(any(Usuario.class))).thenAnswer(inv -> {
      Usuario saved = inv.getArgument(0);
      saved.setId(88L);
      return saved;
    });
    when(this.jwtService.generateToken(any(), any(Usuario.class))).thenReturn("oauth-jwt");

    this.handler.onAuthenticationSuccess(request, response, authentication);

    ArgumentCaptor<UsuarioRegistradoEvent> eventCaptor =
        ArgumentCaptor.forClass(UsuarioRegistradoEvent.class);
    verify(this.applicationEventPublisher).publishEvent(eventCaptor.capture());
    assertThat(eventCaptor.getValue().id()).isEqualTo(88L);
    assertThat(eventCaptor.getValue().email()).isEqualTo("nuevo.oauth@example.com");
    assertThat(eventCaptor.getValue().rol()).isEqualTo("DONANTE");
    verify(response).sendRedirect("http://localhost:8085/login-success?token=oauth-jwt");
  }

  @Test
  @DisplayName("Idempotencia: OAuth2 usuario existente no guarda ni publica evento")
  void onAuthenticationSuccessUsuarioExistenteNoPublicaEvento() throws Exception {
    Usuario existente = new Usuario("existente", "existente@example.com", null, Rol.DONANTE);
    existente.setId(9L);

    OAuth2User oauth2User = mock(OAuth2User.class);
    when(oauth2User.getAttribute("email")).thenReturn("existente@example.com");
    when(oauth2User.getAttribute("name")).thenReturn("Existente");

    Authentication authentication = mock(Authentication.class);
    when(authentication.getPrincipal()).thenReturn(oauth2User);

    HttpServletRequest request = mock(HttpServletRequest.class);
    HttpServletResponse response = mock(HttpServletResponse.class);

    when(this.usuariosRepository.findByEmail("existente@example.com"))
        .thenReturn(Optional.of(existente));
    when(this.jwtService.generateToken(any(), eq(existente))).thenReturn("oauth-jwt");

    this.handler.onAuthenticationSuccess(request, response, authentication);

    verify(this.usuariosRepository, never()).save(any(Usuario.class));
    verify(this.applicationEventPublisher, never()).publishEvent(any());
    verify(response).sendRedirect("http://localhost:8085/login-success?token=oauth-jwt");
  }
}

package com.donatrack.servicioautenticacion.authentication;

import com.donatrack.servicioautenticacion.domain.Rol;
import com.donatrack.servicioautenticacion.domain.Usuario;
import com.donatrack.servicioautenticacion.events.UsuarioRegistradoEvent;
import com.donatrack.servicioautenticacion.repositories.UsuariosRepository;
import com.donatrack.servicioautenticacion.services.JwtService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

@Component
@RequiredArgsConstructor
public class OAuth2AuthenticationSuccessHandler implements AuthenticationSuccessHandler {

  private final UsuariosRepository usuariosRepository;
  private final JwtService jwtService;
  private final ApplicationEventPublisher applicationEventPublisher;

  @Value("${app.frontend.base-url}")
  private String frontendBaseUrl;

  @Override
  public void onAuthenticationSuccess(HttpServletRequest request,
      HttpServletResponse response, Authentication authentication)
      throws IOException, ServletException {

    OAuth2User userDetails = (OAuth2User) authentication.getPrincipal();

    // 1. Extracción de identidad externa (compatible con Google y GitHub)
    String email = userDetails.getAttribute("email");
    if (email == null || email.isBlank()) {
      String login = userDetails.getAttribute("login");
      email = (login != null ? login : "oauth2_user") + "@github.com";
    }

    String username = userDetails.getAttribute("name");
    if (username == null || username.isBlank()) {
      username = userDetails.getAttribute("login");
    }
    if (username == null || username.isBlank()) {
      username = email.split("@")[0];
    }

    // 2. Aprovisionamiento Just-In-Time (JIT Provisioning)
    final String finalUsername = username;
    final String finalEmail = email;
    Usuario usuario = this.usuariosRepository.findByEmail(finalEmail).orElseGet(() -> {
      Usuario nuevoUsuario = new Usuario();

      // Evitar colisión de username si ya existe
      String candidateUsername = finalUsername;
      if (this.usuariosRepository.findByUsername(candidateUsername).isPresent()) {
        candidateUsername = candidateUsername + "_" + (System.currentTimeMillis() % 10000);
      }

      nuevoUsuario.setUsername(candidateUsername);
      nuevoUsuario.setEmail(finalEmail);
      nuevoUsuario.setRol(Rol.DONANTE);
      // asigno rol de donante por default ya que dice en el tp que
      // Login Unificado: El login es el mismo para todos los actores del sistema.
      // Los roles se definen posteriormente por los administradores
      nuevoUsuario.setCuentaBloqueada(false);
      nuevoUsuario.setIntentosFallidos(0);

      Usuario guardado = this.usuariosRepository.save(nuevoUsuario);
      this.applicationEventPublisher.publishEvent(new UsuarioRegistradoEvent(
          guardado.getId(), guardado.getEmail(), guardado.getRol().name()));
      return guardado;
    });

    // 3. Generación del token JWT
    Map<String, Object> extraClaims = Map.of(
        "rol", usuario.getRol().name(),
        "email", usuario.getEmail()
    );
    String token = this.jwtService.generateToken(extraClaims, usuario);

    // 4. Redirección al frontend entregando el token
    String targetUrl = UriComponentsBuilder.fromUriString(this.frontendBaseUrl + "/login-success")
        .queryParam("token", token)
        .build().toUriString();

    response.sendRedirect(targetUrl);
  }
}
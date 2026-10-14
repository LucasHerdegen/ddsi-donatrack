package com.donatrack.frontend.controllers;

import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.exceptions.BackendNoDisponibleException;
import com.donatrack.frontend.exceptions.CredencialesInvalidasException;
import com.donatrack.frontend.services.AutenticacionService;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.annotation.RegisteredOAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador que maneja el callback exitoso del flujo OAuth2.
 *
 * Spring Security (configurado en SecurityConfig) procesa el authorization code
 * exchange server-to-server con Google/GitHub. Una vez exitoso, redirige aquí.
 * Aquí extraemos el token del proveedor y se lo mandamos al servicio-autenticacion
 * para obtener nuestro JWT propio y crear la SesionUsuario.
 *
 * El servicio-autenticacion queda 100% Stateless: nunca ve una HttpSession.
 */
@Controller
public class OAuthCallbackController {

  private static final Logger log = LoggerFactory.getLogger(OAuthCallbackController.class);
  private static final String ATRIBUTO_SESION = AuthController.ATRIBUTO_SESION;

  private final AutenticacionService autenticacionService;

  public OAuthCallbackController(AutenticacionService autenticacionService) {
    this.autenticacionService = autenticacionService;
  }

  /**
   * Punto de entrada post-OAuth2 para Google (usa OIDC → tiene id_token) o GitHub.
   */
  @GetMapping("/oauth2/callback/success")
  public String callbackExitoso(
      @AuthenticationPrincipal OAuth2User oAuth2User,
      Authentication authentication,
      @RegisteredOAuth2AuthorizedClient OAuth2AuthorizedClient authorizedClient,
      HttpSession session,
      RedirectAttributes redirectAttributes) {

    String provider = "google";
    if (authentication instanceof OAuth2AuthenticationToken oauthToken) {
      provider = oauthToken.getAuthorizedClientRegistrationId();
    } else if (authorizedClient != null && authorizedClient.getClientRegistration() != null) {
      provider = authorizedClient.getClientRegistration().getRegistrationId();
    }

    String token = null;

    // Google devuelve un OidcUser con id_token (JWT verificable offline)
    // GitHub devuelve un OAuth2User simple con access_token opaco
    if (oAuth2User instanceof OidcUser oidcUser && oidcUser.getIdToken() != null) {
      token = oidcUser.getIdToken().getTokenValue();
    } else if (authorizedClient != null && authorizedClient.getAccessToken() != null) {
      token = authorizedClient.getAccessToken().getTokenValue();
    }

    if (token == null) {
      log.error("No se pudo obtener el token de OAuth2 para el proveedor {}", provider);
      redirectAttributes.addFlashAttribute("error", "No se pudo obtener el token de autenticación de " + provider + ".");
      return "redirect:/login";
    }

    try {
      SesionUsuario sesion = this.autenticacionService.socialLogin(token, provider);
      session.setAttribute(ATRIBUTO_SESION, sesion);
      return "redirect:/home";
    } catch (CredencialesInvalidasException e) {
      log.warn("Credenciales inválidas en social login con {}: {}", provider, e.getMessage());
      redirectAttributes.addFlashAttribute("error", "No pudimos verificar tu cuenta de " + provider + ". Intentá de nuevo.");
      return "redirect:/login";
    } catch (BackendNoDisponibleException e) {
      log.error("Backend no disponible o error al autenticar con {}: {}", provider, e.getMessage());
      redirectAttributes.addFlashAttribute("error", "El servicio de autenticación no está disponible o rechazó la autenticación. Por favor revisá la configuración.");
      return "redirect:/login";
    } catch (Exception e) {
      log.error("Error inesperado en social login con {}: ", provider, e);
      redirectAttributes.addFlashAttribute("error", "Ocurrió un error inesperado al procesar el inicio de sesión.");
      return "redirect:/login";
    }
  }
}

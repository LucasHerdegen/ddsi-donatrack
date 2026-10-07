package com.donatrack.frontend.controllers;


import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.exceptions.BackendNoDisponibleException;
import com.donatrack.frontend.exceptions.CredencialesInvalidasException;
import com.donatrack.frontend.services.AutenticacionService;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.annotation.RegisteredOAuth2AuthorizedClient;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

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

  private static final String ATRIBUTO_SESION = AuthController.ATRIBUTO_SESION;

  private final AutenticacionService autenticacionService;

  public OAuthCallbackController(AutenticacionService autenticacionService) {
    this.autenticacionService = autenticacionService;
  }

  /**
   * Punto de entrada post-OAuth2 para Google (usa OIDC → tiene id_token).
   * Spring inyecta el OidcUser con toda la info del usuario ya verificada por Google.
   */
  @GetMapping("/oauth2/callback/success")
  public String callbackExitoso(
      @AuthenticationPrincipal OAuth2User oAuth2User,
      @RegisteredOAuth2AuthorizedClient OAuth2AuthorizedClient authorizedClient,
      HttpSession session,
      Model model) {

    String provider = authorizedClient.getClientRegistration().getRegistrationId(); // "google" o "github"
    String token;

    // Google devuelve un OidcUser con id_token (JWT verificable offline)
    // GitHub devuelve un OAuth2User simple con access_token opaco
    if (oAuth2User instanceof OidcUser oidcUser) {
      // Google: usamos el id_token para verificación offline en el backend
      token = oidcUser.getIdToken().getTokenValue();
    } else {
      // GitHub: usamos el access_token para llamar a la API /user en el backend
      token = authorizedClient.getAccessToken().getTokenValue();
    }

    try {
      SesionUsuario sesion = this.autenticacionService.socialLogin(token, provider);
      session.setAttribute(ATRIBUTO_SESION, sesion);
      return "redirect:/home";
    } catch (CredencialesInvalidasException e) {
      model.addAttribute("error", "No pudimos verificar tu cuenta de " + provider + ". Intentá de nuevo.");
      return "auth/login";
    } catch (BackendNoDisponibleException e) {
      model.addAttribute("error", "El servicio de autenticación no está disponible. Intentá de nuevo en unos minutos.");
      return "auth/login";
    }
  }
}

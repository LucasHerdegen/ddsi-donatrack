package com.donatrack.frontend.services.implems;

import com.donatrack.frontend.config.LectorDeToken;
import com.donatrack.frontend.dto.api.auth.AuthDto;
import com.donatrack.frontend.dto.api.auth.ClaimsDeToken;
import com.donatrack.frontend.dto.api.auth.SocialLoginRequestDto;
import com.donatrack.frontend.dto.api.auth.UsuarioLoginDto;
import com.donatrack.frontend.dto.api.auth.UsuarioPostDto;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.exceptions.BackendNoDisponibleException;
import com.donatrack.frontend.exceptions.CredencialesInvalidasException;
import com.donatrack.frontend.exceptions.DemasiadasSolicitudesException;
import com.donatrack.frontend.exceptions.UsuarioDuplicadoException;
import com.donatrack.frontend.services.AutenticacionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class AutenticacionServiceImplem implements AutenticacionService {

  private static final Logger log = LoggerFactory.getLogger(AutenticacionServiceImplem.class);
  private static final String RUTA_REGISTRO = "/api/auth/register";
  private static final String RUTA_LOGIN = "/api/auth/login";
  private static final String RUTA_SOCIAL_LOGIN = "/api/auth/social-login";

  private final RestClient restClient;
  private final LectorDeToken lectorDeToken;

  public AutenticacionServiceImplem(
      RestClient restClient,
      LectorDeToken lectorDeToken) {
    this.restClient = restClient;
    this.lectorDeToken = lectorDeToken;
  }

  public SesionUsuario login(String identificador, String password) {
    return sesionDe(pedirLogin(identificador, password));
  }

  public SesionUsuario registrar(String username, String email, String password, String rol) {
    return sesionDe(pedirRegistro(username, email, password, rol));
  }

  @Override
  public SesionUsuario socialLogin(String token, String provider) {
    try {
      AuthDto auth = exigirToken(this.restClient.post()
          .uri(RUTA_SOCIAL_LOGIN)
          .contentType(MediaType.APPLICATION_JSON)
          .body(new SocialLoginRequestDto(token, provider))
          .retrieve()
          .body(AuthDto.class));
      return sesionDe(auth);
    } catch (HttpClientErrorException.TooManyRequests e) {
      throw convertirTooManyRequests(e);
    } catch (HttpClientErrorException.Unauthorized e) {
      throw new CredencialesInvalidasException(
          "El token de " + provider + " es inválido o fue rechazado");
    } catch (RestClientException e) {
      throw new BackendNoDisponibleException("No se pudo completar el login con " + provider);
    }
  }

  private SesionUsuario sesionDe(AuthDto auth) {
    ClaimsDeToken claims = this.lectorDeToken.leer(auth.token());

    return new SesionUsuario(claims.id(), claims.username(), claims.rol(), auth.token());
  }

  private AuthDto pedirLogin(String identificador, String password) {
    try {
      return exigirToken(this.restClient.post()
          .uri(RUTA_LOGIN)
          .contentType(MediaType.APPLICATION_JSON)
          .body(new UsuarioLoginDto(identificador, password))
          .retrieve()
          .body(AuthDto.class));
    } catch (HttpClientErrorException.TooManyRequests e) {
      throw convertirTooManyRequests(e);
    } catch (HttpClientErrorException.Unauthorized e) {
      throw new CredencialesInvalidasException("Usuario o contraseña incorrectos");
    } catch (RestClientException e) {
      log.warn("Error al consultar POST {} para {}: {}", RUTA_LOGIN, identificador, e.getMessage());
      throw new BackendNoDisponibleException("No se pudo consultar servicio-autenticacion");
    }
  }

  private AuthDto pedirRegistro(String username, String email, String password, String rol) {
    try {
      return exigirToken(this.restClient.post()
          .uri(RUTA_REGISTRO)
          .contentType(MediaType.APPLICATION_JSON)
          .body(new UsuarioPostDto(username, email, password, rol))
          .retrieve()
          .body(AuthDto.class));
    } catch (HttpClientErrorException.TooManyRequests e) {
      throw convertirTooManyRequests(e);
    } catch (HttpClientErrorException.Conflict e) {
      throw new UsuarioDuplicadoException("Ya existe una cuenta con ese usuario o correo");
    } catch (RestClientException e) {
      throw new BackendNoDisponibleException("No se pudo consultar servicio-autenticacion");
    }
  }

  private DemasiadasSolicitudesException convertirTooManyRequests(
      HttpClientErrorException.TooManyRequests ex) {
    long segundos = 60L;
    HttpHeaders headers = ex.getResponseHeaders();
    if (headers != null) {
      String retryAfter = headers.getFirst("Retry-After");
      if (retryAfter != null) {
        try {
          segundos = Long.parseLong(retryAfter.trim());
        } catch (NumberFormatException expected) {
          segundos = 60L;
        }
      }
    }
    return DemasiadasSolicitudesException.desdeRespuesta(segundos, null);
  }

  private AuthDto exigirToken(AuthDto auth) {
    if (auth == null || auth.token() == null) {
      throw new BackendNoDisponibleException("servicio-autenticacion no devolvio un token");
    }

    return auth;
  }
}

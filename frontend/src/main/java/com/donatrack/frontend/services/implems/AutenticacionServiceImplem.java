package com.donatrack.frontend.services.implems;

import com.donatrack.frontend.dto.api.auth.AuthDto;
import com.donatrack.frontend.dto.api.auth.UsuarioDto;
import com.donatrack.frontend.dto.api.auth.UsuarioLoginDto;
import com.donatrack.frontend.dto.api.auth.UsuarioPostDto;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.exceptions.BackendNoDisponibleException;
import com.donatrack.frontend.exceptions.CredencialesInvalidasException;
import com.donatrack.frontend.exceptions.UsuarioDuplicadoException;
import com.donatrack.frontend.services.AutenticacionService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class AutenticacionServiceImplem implements AutenticacionService {

  private static final String RUTA_REGISTRO = "/api/auth/register";
  private static final String RUTA_LOGIN = "/api/auth/login";
  private static final String RUTA_USUARIO = "/api/auth/me";

  private final RestClient restClient;

  public AutenticacionServiceImplem(
      @Qualifier("restClientAutenticacion") RestClient restClient) {
    this.restClient = restClient;
  }

  public SesionUsuario login(String identificador, String password) {
    AuthDto auth = pedirLogin(identificador, password);
    UsuarioDto usuario = pedirUsuario(auth);

    return new SesionUsuario(usuario.username(), usuario.rol(), auth.token());
  }

  public SesionUsuario registrar(String username, String email, String password, String rol) {
    AuthDto auth = pedirRegistro(username, email, password, rol);

    return new SesionUsuario(username, rol, auth.token());
  }

  private AuthDto pedirLogin(String identificador, String password) {
    try {
      return exigirToken(this.restClient.post()
          .uri(RUTA_LOGIN)
          .contentType(MediaType.APPLICATION_JSON)
          .body(new UsuarioLoginDto(identificador, password))
          .retrieve()
          .body(AuthDto.class));
    } catch (HttpClientErrorException.Unauthorized e) {
      throw new CredencialesInvalidasException("Usuario o contraseña incorrectos");
    } catch (RestClientException e) {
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
    } catch (HttpClientErrorException.Conflict e) {
      throw new UsuarioDuplicadoException("Ya existe una cuenta con ese usuario o correo");
    } catch (RestClientException e) {
      throw new BackendNoDisponibleException("No se pudo consultar servicio-autenticacion");
    }
  }

  private UsuarioDto pedirUsuario(AuthDto auth) {
    UsuarioDto usuario;

    try {
      usuario = this.restClient.get()
          .uri(RUTA_USUARIO)
          .header(HttpHeaders.AUTHORIZATION, auth.tokenType() + " " + auth.token())
          .retrieve()
          .body(UsuarioDto.class);
    } catch (RestClientException e) {
      throw new BackendNoDisponibleException("No se pudo consultar servicio-autenticacion");
    }

    if (usuario == null) {
      throw new BackendNoDisponibleException("servicio-autenticacion no devolvio el usuario");
    }

    return usuario;
  }

  private AuthDto exigirToken(AuthDto auth) {
    if (auth == null || auth.token() == null) {
      throw new BackendNoDisponibleException("servicio-autenticacion no devolvio un token");
    }

    return auth;
  }
}

package com.donatrack.frontend.mocks;

import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.exceptions.CredencialesInvalidasException;
import com.donatrack.frontend.exceptions.UsuarioDuplicadoException;

import java.util.List;

public final class UsuariosDeEjemplo {

  /**
   * Un usuario de prueba, con las dos credenciales con las que puede entrar.
   */
  private record UsuarioDeEjemplo(String username, String email, String password, String rol) {

    boolean respondeA(String identificador) {
      return this.username.equalsIgnoreCase(identificador)
          || this.email.equalsIgnoreCase(identificador);
    }
  }

  private static final List<UsuarioDeEjemplo> USUARIOS = List.of(
      new UsuarioDeEjemplo("donante", "donante@ejemplo.com", "donante123", "DONANTE"),
      new UsuarioDeEjemplo("entidad", "entidad@ejemplo.com", "entidad123", "ENTIDAD_BENEFICIARIA"),
      new UsuarioDeEjemplo("admin", "admin@ejemplo.com", "admin123", "ADMIN")
  );

  private UsuariosDeEjemplo() {
  }

  public static SesionUsuario login(String identificador, String password) {
    return USUARIOS.stream()
        .filter(usuario -> usuario.respondeA(identificador))
        .filter(usuario -> usuario.password().equals(password))
        .findFirst()
        // La sesión guarda el username, no lo que se haya tipeado: quien entra
        // con su correo igual tiene que ver su nombre de usuario en el header.
        .map(usuario -> new SesionUsuario(
            usuario.username(), usuario.rol(), "token-simulado", true))
        // El mensaje no distingue cuál de los dos falló, por CA-5.1.3.
        .orElseThrow(() -> new CredencialesInvalidasException("Usuario o contraseña incorrectos"));
  }

  /**
   * Rechaza tanto el usuario repetido como el correo repetido. Si el correo
   * sirve para entrar, dos cuentas con el mismo correo harían ambiguo el login.
   */
  public static void registrar(String username, String email) {
    if (USUARIOS.stream().anyMatch(usuario -> usuario.respondeA(username))) {
      throw new UsuarioDuplicadoException("Ya existe una cuenta con ese nombre de usuario");
    }

    if (USUARIOS.stream().anyMatch(usuario -> usuario.respondeA(email))) {
      throw new UsuarioDuplicadoException("Ya existe una cuenta con ese correo electrónico");
    }
  }
}

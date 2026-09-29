package com.donatrack.frontend.services;

import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.exceptions.CredencialesInvalidasException;
import com.donatrack.frontend.exceptions.UsuarioDuplicadoException;

import java.util.Map;

public final class UsuariosDeEjemplo {

  private static final Map<String, String> PASSWORDS = Map.of(
      "donante", "donante123",
      "entidad", "entidad123",
      "admin", "admin123"
  );

  private static final Map<String, String> ROLES = Map.of(
      "donante", "DONANTE",
      "entidad", "ENTIDAD_BENEFICIARIA",
      "admin", "ADMIN"
  );

  private UsuariosDeEjemplo() {
  }

  public static SesionUsuario login(String username, String password) {
    String esperada = PASSWORDS.get(username);

    if (esperada == null || !esperada.equals(password)) {
      throw new CredencialesInvalidasException("Usuario o contraseña incorrectos");
    }

    return new SesionUsuario(username, ROLES.get(username), "token-simulado", true);
  }

  public static void registrar(String username) {
    if (PASSWORDS.containsKey(username)) {
      throw new UsuarioDuplicadoException("Ya existe una cuenta con ese nombre de usuario");
    }
  }
}

package com.donatrack.serviciodonaciones.events;

public record CrearUsuarioEvent(String email, String username, String rol, String password) {

  @Override
  public String toString() {
    return "CrearUsuarioEvent[email=" + email + ", username=" + username + ", rol=" + rol
        + ", password=[REDACTED]]";
  }
}

package com.donatrack.servicioautenticacion.dtos.commands;

public record CrearUsuarioCommand(String email, String username, String rol, String password) {

  @Override
  public String toString() {
    return "CrearUsuarioCommand[email=" + email + ", username=" + username + ", rol=" + rol
        + ", password=[REDACTED]]";
  }
}

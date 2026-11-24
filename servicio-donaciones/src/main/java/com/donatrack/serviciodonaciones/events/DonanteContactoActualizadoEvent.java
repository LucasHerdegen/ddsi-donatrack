package com.donatrack.serviciodonaciones.events;

public record DonanteContactoActualizadoEvent(Long idUsuario, String email, String telefono) {

  @Override
  public String toString() {
    return "DonanteContactoActualizadoEvent[idUsuario=" + idUsuario + "]";
  }
}

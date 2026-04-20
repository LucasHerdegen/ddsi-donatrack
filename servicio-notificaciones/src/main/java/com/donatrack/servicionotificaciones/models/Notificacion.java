package com.donatrack.servicionotificaciones.models;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Notificacion {
  public Notificacion(MedioDeContacto destinatario, String mensaje, Boolean completada) {
    this.destinatario = destinatario;
    this.mensaje = mensaje;
    this.completada = completada;
  }

  private MedioDeContacto destinatario;
  private String mensaje;
  private Boolean completada;

  public void completar() {
    this.completada = true;
  }
}

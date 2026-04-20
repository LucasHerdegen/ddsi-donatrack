package com.donatrack.servicionotificaciones.models;

public class Notificacion {
  private MedioDeContacto destinatario;
  private String mensaje;
  private Boolean completada;

  public void completar() {
    this.completada = true;
  }
}

package com.donatrack.servicionotificaciones.domain;

import lombok.Getter;
import lombok.Setter;


public class Notificacion
{
  @Getter
  @Setter
  private Long id;

  @Getter
  private final String mensaje;

  @Getter
  private boolean completada;

  private final Usuario usuario;

  public Notificacion(String mensaje, Usuario usuario)
  {
    this.id = null;
    this.mensaje = mensaje;
    this.completada = false;
    this.usuario = new Usuario(usuario);
  }

  public void completar()
  {
    this.completada = true;
  }

  public Usuario getUsuario()
  {
    return new Usuario(this.usuario);
  }
}

package com.donatrack.servicionotificaciones.domain;

import com.donatrack.servicionotificaciones.repositories.NotificacionRepository;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;


public class Notificacion {
  @Getter
  @Setter
  private Long id;

  private Mensaje mensaje;
  @Getter
  private boolean completada;
  private Usuario usuario;

  public Notificacion(Notificacion notificacion) {
    this.id = notificacion.getId();
    this.mensaje = notificacion.getMensaje();
    this.completada = notificacion.isCompletada();
    this.usuario = new Usuario(notificacion.getUsuario());
  }

  public Notificacion(Mensaje mensaje, Usuario usuario) {
    this.id = null;
    this.mensaje = new Mensaje(mensaje);
    this.completada = false;
    this.usuario = new Usuario(usuario);
  }

  public void completar() {
    this.completada = true;
  }

  public Usuario getUsuario() {
    return new Usuario(this.usuario);
  }

  public Mensaje getMensaje() {
    return new Mensaje(this.mensaje);
  }
}

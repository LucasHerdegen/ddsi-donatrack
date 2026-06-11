package com.donatrack.servicionotificaciones.domain;

import java.util.Date;
import lombok.Getter;
import lombok.Setter;

public class Usuario {
  @Getter
  @Setter
  private Long id;

  private Date fechaUltimaDonancion;

  @Getter
  private GestorContactos gestorContactos;

  public Usuario(Usuario usuario) {
    this.id = usuario.getId();
    this.fechaUltimaDonancion = usuario.getFechaUltimaDonancion();
    this.gestorContactos = usuario.getGestorContactos();
  }

  public Usuario() {
    this.id = null;
    this.fechaUltimaDonancion = null;
    this.gestorContactos = new GestorContactos();
  }

  public Date getFechaUltimaDonancion() {
    if (this.fechaUltimaDonancion == null) {
      return null;
    }
    return new Date(this.fechaUltimaDonancion.getTime());
  }

  public void setFechaUltimaDonancion(Date date) {
    this.fechaUltimaDonancion = new Date(date.getTime());
  }
}

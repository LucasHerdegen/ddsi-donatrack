package com.donatrack.servicionotificaciones.domain;

import lombok.Data;

@Data
public class Mensaje {
  private String titulo;
  private String contenido;

  public Mensaje(Mensaje mensaje) {
    this.titulo = mensaje.getTitulo();
    this.contenido = mensaje.getContenido();
  }

  public Mensaje(String titulo, String contenido) {
    this.titulo = titulo;
    this.contenido = contenido;
  }
}

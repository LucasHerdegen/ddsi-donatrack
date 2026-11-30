package com.donatrack.servicionotificaciones.utils;

public class GeneradorID {
  private long siguiente;

  public GeneradorID() {
    this(1L);
  }

  public GeneradorID(long valorInicial) {
    this.siguiente = valorInicial;
  }

  public long siguiente() {
    return siguiente++;
  }
}

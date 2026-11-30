package com.donatrack.servicioincentivos.exceptions;

public class Top3NotFoundException extends RuntimeException {
  public Top3NotFoundException(int anio, int mes) {
    super("Top 3 no encontrado para " + anio + "/" + mes);
  }
}

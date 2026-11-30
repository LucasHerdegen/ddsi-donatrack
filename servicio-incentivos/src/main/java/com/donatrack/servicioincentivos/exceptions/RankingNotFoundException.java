package com.donatrack.servicioincentivos.exceptions;

public class RankingNotFoundException extends RuntimeException {
  public RankingNotFoundException(int anio, int mes) {
    super("Ranking no encontrado para " + anio + "/" + mes);
  }
}

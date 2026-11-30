package com.donatrack.servicioincentivos.exceptions;

public class PeriodoRankingInvalidoException extends RuntimeException {

  public PeriodoRankingInvalidoException(int anio, int mes, Throwable cause) {
    super("Período de ranking inválido (%d/%d). El mes debe estar entre 1 y 12."
        .formatted(mes, anio), cause);
  }
}

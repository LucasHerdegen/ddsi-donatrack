package com.donatrack.servicionotificaciones.exceptions;

public class EnvioPermanenteException extends RuntimeException {

  public EnvioPermanenteException(String message) {
    super(message);
  }

  public EnvioPermanenteException(String message, Throwable cause) {
    super(message, cause);
  }
}

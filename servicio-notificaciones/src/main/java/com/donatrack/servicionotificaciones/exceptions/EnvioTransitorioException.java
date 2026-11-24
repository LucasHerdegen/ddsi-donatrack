package com.donatrack.servicionotificaciones.exceptions;

public class EnvioTransitorioException extends RuntimeException {

  public EnvioTransitorioException(String message) {
    super(message);
  }

  public EnvioTransitorioException(String message, Throwable cause) {
    super(message, cause);
  }
}

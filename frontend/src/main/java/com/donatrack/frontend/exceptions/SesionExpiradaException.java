package com.donatrack.frontend.exceptions;

/**
 * Excepción lanzada cuando el API Gateway rechaza una sesión activa con HTTP 401 Unauthorized.
 */
public class SesionExpiradaException extends RuntimeException {

  public SesionExpiradaException(String message) {
    super(message);
  }
}

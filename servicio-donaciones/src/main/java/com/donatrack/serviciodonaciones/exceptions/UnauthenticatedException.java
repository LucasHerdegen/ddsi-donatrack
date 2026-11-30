package com.donatrack.serviciodonaciones.exceptions;

public class UnauthenticatedException extends RuntimeException {

  public UnauthenticatedException(String message) {
    super(message);
  }
}

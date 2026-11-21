package com.donatrack.frontend.exceptions;

import java.io.Serial;

public class CambioPasswordInvalidoException extends RuntimeException {

  @Serial
  private static final long serialVersionUID = 1L;

  public CambioPasswordInvalidoException(String message) {
    super(message);
  }
}

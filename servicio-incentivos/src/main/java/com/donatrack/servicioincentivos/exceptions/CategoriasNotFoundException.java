package com.donatrack.servicioincentivos.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
public class CategoriasNotFoundException extends RuntimeException {
  public CategoriasNotFoundException() {
    super("No se encontraron categorías de donantes configuradas");
  }
}

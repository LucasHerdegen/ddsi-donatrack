package com.donatrack.servicioincentivos.exceptions;

public class DonanteNotFoundException extends RuntimeException {
  public DonanteNotFoundException(Long id) {
    super("Donante not found with id: " + id);
  }
}

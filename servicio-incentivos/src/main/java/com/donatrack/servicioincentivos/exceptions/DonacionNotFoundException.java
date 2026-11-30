package com.donatrack.servicioincentivos.exceptions;

public class DonacionNotFoundException extends RuntimeException {
  public DonacionNotFoundException(Long donacionId) {
    super("Donacion no encontrada: " + donacionId);
  }
}

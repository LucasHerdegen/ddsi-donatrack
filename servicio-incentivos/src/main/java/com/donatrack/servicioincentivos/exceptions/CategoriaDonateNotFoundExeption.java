package com.donatrack.servicioincentivos.exceptions;

public class CategoriaDonateNotFoundExeption extends RuntimeException {
  public CategoriaDonateNotFoundExeption(long idCatsig) {
    super("Categoría no encontrada con ID: " + idCatsig);
  }
}

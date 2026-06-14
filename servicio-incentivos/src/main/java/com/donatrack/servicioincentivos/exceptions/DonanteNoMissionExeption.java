package com.donatrack.servicioincentivos.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class DonanteNoMissionExeption extends RuntimeException {
  public DonanteNoMissionExeption(Long id) {
    super("El Donante " + id + " no tiene misiones asignadas");
  }
}

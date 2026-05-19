package com.donatrack.servicioincentivos.handlers;

import com.donatrack.servicioincentivos.exceptions.DonanteNotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(DonanteNotFoundException.class)
  public ResponseEntity<String> handleDonanteNotFound(DonanteNotFoundException ex) {
    return ResponseEntity.status(404).body(ex.getMessage());
  }
}

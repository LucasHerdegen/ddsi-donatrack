package com.donatrack.servicionotificaciones.controllers.advice;

import com.donatrack.servicionotificaciones.dto.errors.ErrorResponse;
import com.donatrack.servicionotificaciones.exceptions.NotificacionNullException;
import com.donatrack.servicionotificaciones.exceptions.UsuarioNullException;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
class GlobalExceptionHandler {

  @ExceptionHandler(UsuarioNullException.class)
  public ResponseEntity<ErrorResponse> usuarioNotFound(UsuarioNullException usuarioNullException) {
    return build(HttpStatus.NOT_FOUND, "not_found", usuarioNullException.getMessage());
  }

  private ResponseEntity<ErrorResponse> build(HttpStatus estado, String error, String message) {
    return ResponseEntity.status(estado)
        .body(new ErrorResponse(error, message, Instant.now()));
  }
}

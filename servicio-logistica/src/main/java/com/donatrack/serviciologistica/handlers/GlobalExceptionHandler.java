package com.donatrack.serviciologistica.handlers;

import com.donatrack.serviciologistica.exceptions.AccesoDenegadoException;
import com.donatrack.serviciologistica.exceptions.CamionNullException;
import com.donatrack.serviciologistica.exceptions.EntregaNullException;
import com.donatrack.serviciologistica.exceptions.InvalidTransitionException;
import java.util.HashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@ControllerAdvice
public class GlobalExceptionHandler {
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<Map<String, String>> handleValidationExceptions(
      MethodArgumentNotValidException ex) {
    Map<String, String> errors = new HashMap<>();
    ex.getBindingResult().getFieldErrors().forEach(error ->
        errors.put(
            error.getField(),
            error.getDefaultMessage() != null ? error.getDefaultMessage() : "Valor inválido"));
    return ResponseEntity.badRequest().body(errors);
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<Map<String, String>> handleUnreadableMessage(
      HttpMessageNotReadableException ex) {
    return ResponseEntity.badRequest()
        .body(Map.of("error", "El cuerpo de la solicitud es obligatorio y debe ser JSON válido"));
  }

  @ExceptionHandler(MethodArgumentTypeMismatchException.class)
  public ResponseEntity<Map<String, String>> handleTypeMismatch(
      MethodArgumentTypeMismatchException ex) {
    return ResponseEntity.badRequest()
        .body(Map.of("error", "Parámetro inválido: " + ex.getName()));
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<Map<String, String>> handleIllegalArgument(IllegalArgumentException ex) {
    return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
  }

  @ExceptionHandler(InvalidTransitionException.class)
  public ResponseEntity<Map<String, String>> handleTransitionException(
      InvalidTransitionException ex) {
    return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
  }

  @ExceptionHandler(EntregaNullException.class)
  public ResponseEntity<Map<String, String>> handleEntregaException(EntregaNullException ex) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage()));
  }

  @ExceptionHandler(CamionNullException.class)
  public ResponseEntity<Map<String, String>> handleCamionException(CamionNullException ex) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage()));
  }

  @ExceptionHandler(AccesoDenegadoException.class)
  public ResponseEntity<Map<String, String>> handleAccesoDenegado(AccesoDenegadoException ex) {
    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", ex.getMessage()));
  }
}

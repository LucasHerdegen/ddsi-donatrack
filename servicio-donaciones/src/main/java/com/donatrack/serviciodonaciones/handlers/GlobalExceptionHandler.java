package com.donatrack.serviciodonaciones.handlers;

import com.donatrack.serviciodonaciones.exceptions.*;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler
{
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex)
  {
    Map<String, String> errors = new HashMap<>();
    ex.getBindingResult().getFieldErrors().forEach(error ->
        errors.put(error.getField(), error.getDefaultMessage()));
    return ResponseEntity.badRequest().body(errors);
  }

  @ExceptionHandler(ConstraintViolationException.class)
  public ResponseEntity<Map<String, String>> handleConstraintViolationExceptions(
      ConstraintViolationException ex)
  {
    Map<String, String> errors = new HashMap<>();
    ex.getConstraintViolations().forEach(violation ->
        errors.put(violation.getPropertyPath().toString(), violation.getMessage()));
    return ResponseEntity.badRequest().body(errors);
  }

  @ExceptionHandler(SubcategoriaNullException.class)
  public ResponseEntity<String> handleSubcategoriaException(SubcategoriaNullException ex)
  {
    return ResponseEntity.badRequest().body(ex.getMessage());
  }

  @ExceptionHandler(DonanteNullException.class)
  public ResponseEntity<String> handleDonanteException(DonanteNullException ex)
  {
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
  }

  @ExceptionHandler(DonacionNullException.class)
  public ResponseEntity<String> handleDonacionException(DonacionNullException ex)
  {
    return ResponseEntity.notFound().build();
  }

  @ExceptionHandler(InvalidTransitionException.class)
  public ResponseEntity<String> handleTransitionException(InvalidTransitionException ex)
  {
    return ResponseEntity.badRequest().body(ex.getMessage());
  }

  @ExceptionHandler(EntidadBeneficiariaNullException.class)
  public ResponseEntity<String> handleEntidadBeneficiariaException(EntidadBeneficiariaNullException ex)
  {
    return ResponseEntity.badRequest().body(ex.getMessage());
  }

  @ExceptionHandler(UnauthorizedAccessException.class)
  public ResponseEntity<String> handleUnauthorizedAccessException(UnauthorizedAccessException ex)
  {
    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ex.getMessage());
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<String> handleIllegalArgumentException(IllegalArgumentException ex)
  {
    return ResponseEntity.badRequest().body(ex.getMessage());
  }
}

package com.donatrack.servicioautenticacion.handlers;

import com.donatrack.servicioautenticacion.exceptions.UsuarioAlreadyExistsException;
import io.jsonwebtoken.JwtException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler
{
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ProblemDetail handleValidationExceptions(MethodArgumentNotValidException ex)
  {
    ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
        "Error de validacion en los campos enviados");

    Map<String, String> errors = new HashMap<>();

    ex.getBindingResult().getAllErrors().forEach((error) -> {
      String fieldName = ((FieldError) error).getField();
      String errorMessage = error.getDefaultMessage();
      errors.put(fieldName, errorMessage);
    });

    problemDetail.setProperty("errores", errors);

    return problemDetail;
  }

  @ExceptionHandler(UsuarioAlreadyExistsException.class)
  public ProblemDetail handleUsuarioAlreadyExistsException(UsuarioAlreadyExistsException ex)
  {
    return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
  }

  @ExceptionHandler({BadCredentialsException.class, AuthenticationException.class})
  public ProblemDetail handleBadCredentialException(AuthenticationException ex)
  {
    return ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "Credenciales invalidas");
  }

  @ExceptionHandler(JwtException.class)
  public ProblemDetail handleJwtException(JwtException ex)
  {
    return ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "Token JWT invalido o expirado");
  }

  @ExceptionHandler(Exception.class)
  public ProblemDetail handleAllOtherExceptions(Exception ex)
  {
    return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
        "Error: " + ex.getClass().getName() + " - " + ex.getMessage());
  }
}

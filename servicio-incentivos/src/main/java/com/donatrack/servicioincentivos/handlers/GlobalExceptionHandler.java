package com.donatrack.servicioincentivos.handlers;

import com.donatrack.servicioincentivos.exceptions.AccesoDenegadoException;
import com.donatrack.servicioincentivos.exceptions.DonacionNotFoundException;
import com.donatrack.servicioincentivos.exceptions.DonanteNotFoundException;
import com.donatrack.servicioincentivos.exceptions.PeriodoRankingInvalidoException;
import com.donatrack.servicioincentivos.exceptions.RankingNotFoundException;
import com.donatrack.servicioincentivos.exceptions.Top3NotFoundException;
import java.util.stream.Collectors;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@ControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(AccesoDenegadoException.class)
  public ResponseEntity<String> handleAccesoDenegado(AccesoDenegadoException ex) {
    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ex.getMessage());
  }

  @ExceptionHandler(DonanteNotFoundException.class)
  public ResponseEntity<String> handleDonanteNotFound(DonanteNotFoundException ex) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
  }

  @ExceptionHandler(DonacionNotFoundException.class)
  public ResponseEntity<String> handleDonacionNotFound(DonacionNotFoundException ex) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
  }

  @ExceptionHandler(PeriodoRankingInvalidoException.class)
  public ResponseEntity<String> handlePeriodoRankingInvalido(PeriodoRankingInvalidoException ex) {
    return ResponseEntity.badRequest().body(ex.getMessage());
  }

  @ExceptionHandler(RankingNotFoundException.class)
  public ResponseEntity<String> handleRankingNotFound(RankingNotFoundException ex) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
  }

  @ExceptionHandler(Top3NotFoundException.class)
  public ResponseEntity<String> handleTop3NotFound(Top3NotFoundException ex) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<String> handleValidation(MethodArgumentNotValidException ex) {
    String mensaje = ex.getBindingResult().getAllErrors().stream()
        .map(DefaultMessageSourceResolvable::getDefaultMessage)
        .filter(m -> m != null && !m.isBlank())
        .collect(Collectors.joining("; "));
    if (mensaje.isBlank()) {
      mensaje = "Datos de solicitud inválidos";
    }
    return ResponseEntity.badRequest().body(mensaje);
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<String> handleNotReadable(HttpMessageNotReadableException ex) {
    return ResponseEntity.badRequest().body("Cuerpo de la solicitud inválido o incompleto");
  }

  @ExceptionHandler(MethodArgumentTypeMismatchException.class)
  public ResponseEntity<String> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
    return ResponseEntity.badRequest().body("Parámetro de solicitud inválido");
  }
}

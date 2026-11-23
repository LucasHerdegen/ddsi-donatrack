package com.donatrack.servicioincentivos.handlers;

import com.donatrack.servicioincentivos.exceptions.DonacionNotFoundException;
import com.donatrack.servicioincentivos.exceptions.DonanteNotFoundException;
import com.donatrack.servicioincentivos.exceptions.PeriodoRankingInvalidoException;
import com.donatrack.servicioincentivos.exceptions.RankingNotFoundException;
import com.donatrack.servicioincentivos.exceptions.Top3NotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(DonanteNotFoundException.class)
  public ResponseEntity<String> handleDonanteNotFound(DonanteNotFoundException ex) {
    return ResponseEntity.status(404).body(ex.getMessage());
  }

  @ExceptionHandler(DonacionNotFoundException.class)
  public ResponseEntity<String> handleDonacionNotFound(DonacionNotFoundException ex) {
    return ResponseEntity.status(404).body(ex.getMessage());
  }

  @ExceptionHandler(PeriodoRankingInvalidoException.class)
  public ResponseEntity<String> handlePeriodoRankingInvalido(PeriodoRankingInvalidoException ex) {
    return ResponseEntity.badRequest().body(ex.getMessage());
  }

  @ExceptionHandler(RankingNotFoundException.class)
  public ResponseEntity<String> handleRankingNotFound(RankingNotFoundException ex) {
    return ResponseEntity.status(404).body(ex.getMessage());
  }

  @ExceptionHandler(Top3NotFoundException.class)
  public ResponseEntity<String> handleTop3NotFound(Top3NotFoundException ex) {
    return ResponseEntity.status(404).body(ex.getMessage());
  }
}

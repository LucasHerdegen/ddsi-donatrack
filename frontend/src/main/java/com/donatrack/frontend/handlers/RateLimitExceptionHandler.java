package com.donatrack.frontend.handlers;

import com.donatrack.frontend.exceptions.DemasiadasSolicitudesException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

@ControllerAdvice
public class RateLimitExceptionHandler {

  @ExceptionHandler(DemasiadasSolicitudesException.class)
  @ResponseStatus(HttpStatus.TOO_MANY_REQUESTS)
  public String manejarDemasiadasSolicitudes(
      DemasiadasSolicitudesException ex, Model model) {
    model.addAttribute("titulo", "Demasiadas solicitudes");
    model.addAttribute("message", ex.getMessage());
    model.addAttribute("segundosEspera", ex.getSegundosEspera());
    return "error/429";
  }
}

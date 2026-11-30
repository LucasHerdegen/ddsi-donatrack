package com.donatrack.frontend.handlers;

import com.donatrack.frontend.config.SeguridadUtil;
import com.donatrack.frontend.controllers.AuthController;
import com.donatrack.frontend.exceptions.SesionExpiradaException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class SesionExpiradaExceptionHandler {

  @ExceptionHandler(SesionExpiradaException.class)
  public String manejarSesionExpirada(
      SesionExpiradaException ex, HttpServletRequest request) {
    HttpSession existing = request.getSession(false);
    if (existing != null) {
      existing.invalidate();
    }
    String mensaje = (ex.getMessage() != null && !ex.getMessage().isBlank())
        ? ex.getMessage()
        : AuthController.MENSAJE_SESION_EXPIRADA;
    SeguridadUtil.marcarAdvertenciaLogin(request.getSession(true), mensaje);
    return "redirect:/login";
  }
}

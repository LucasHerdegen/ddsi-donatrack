package com.donatrack.frontend.controllers;

import com.donatrack.frontend.config.SeguridadUtil;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.services.NotificacionesService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class NotificacionesNavbarAdvice {

  private final NotificacionesService notificacionesService;

  public NotificacionesNavbarAdvice(NotificacionesService notificacionesService) {
    this.notificacionesService = notificacionesService;
  }

  @ModelAttribute
  public void agregarIndicadorNotificaciones(
      HttpServletRequest request,
      HttpSession session,
      Model model) {
    if (session == null || request == null) {
      return;
    }
    String uri = request.getRequestURI();
    if (uri != null
        && (uri.startsWith("/notificaciones") || uri.startsWith("/entidad/notificaciones"))) {
      return;
    }
    if (!"GET".equalsIgnoreCase(request.getMethod())) {
      return;
    }
    SesionUsuario sesion = (SesionUsuario) session.getAttribute(AuthController.ATRIBUTO_SESION);
    if (sesion == null || sesion.id() == null) {
      return;
    }
    if (SeguridadUtil.esDonante(session) || SeguridadUtil.esAdmin(session)) {
      boolean tieneSinLeer = notificacionesService.tieneNotificacionesSinLeer(sesion.id());
      model.addAttribute("tieneNotificacionesSinLeer", tieneSinLeer);
      return;
    }
    if (SeguridadUtil.esEntidadBeneficiaria(session)
        && !model.containsAttribute("hayNotificacionesNoLeidas")) {
      boolean tieneSinLeer = notificacionesService.tieneNotificacionesSinLeer(sesion.id());
      model.addAttribute("hayNotificacionesNoLeidas", tieneSinLeer);
    }
  }
}

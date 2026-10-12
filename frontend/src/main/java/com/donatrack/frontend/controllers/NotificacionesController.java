package com.donatrack.frontend.controllers;

import com.donatrack.frontend.dto.vistas.NotificacionDto;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.services.NotificacionesService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class NotificacionesController {

  private final NotificacionesService notificacionesService;

  public NotificacionesController(NotificacionesService notificacionesService) {
    this.notificacionesService = notificacionesService;
  }

  @GetMapping({"/notificaciones", "/notificaciones/{id}"})
  public String verNotificaciones(
      @PathVariable(required = false) Long id,
      @RequestParam(value = "id", required = false) Long idParam,
      @RequestParam(value = "donanteId", required = false) Long donanteId,
      HttpSession session,
      Model model) {

    Long idConsultar = id != null ? id : (idParam != null ? idParam : donanteId);

    if (idConsultar == null && session != null) {
      SesionUsuario sesion = (SesionUsuario) session.getAttribute(AuthController.ATRIBUTO_SESION);
      if (sesion != null) {
        idConsultar = sesion.id();
      }
    }

    List<NotificacionDto> notificaciones = (idConsultar != null)
        ? notificacionesService.obtenerNotificaciones(idConsultar)
        : List.of();

    model.addAttribute("notificaciones", notificaciones);
    model.addAttribute("donanteId", idConsultar);
    model.addAttribute("titulo", "Tus Notificaciones");
    model.addAttribute("contenido", "notificaciones/notificaciones");

    return "layout/base";
  }
}

package com.donatrack.frontend.controllers;

import com.donatrack.frontend.services.NotificacionesService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class NotificacionesController {

  private final NotificacionesService notificacionesService;

  public NotificacionesController(NotificacionesService notificacionesService) {
    this.notificacionesService = notificacionesService;
  }

  @GetMapping("/notificaciones")
  public String verNotificaciones(Model model) {
    model.addAttribute("notificaciones", notificacionesService.obtenerNotificaciones());
    model.addAttribute("titulo", "Tus Notificaciones");
    model.addAttribute("contenido", "notificaciones/notificaciones");

    return "layout/base";
  }
}

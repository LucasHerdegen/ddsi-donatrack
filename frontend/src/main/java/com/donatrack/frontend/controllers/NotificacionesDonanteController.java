package com.donatrack.frontend.controllers;

import com.donatrack.frontend.services.NotificacionesDonanteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/donante")
public class NotificacionesDonanteController {

  private final NotificacionesDonanteService notificacionesDonanteService;

  public NotificacionesDonanteController(NotificacionesDonanteService notificacionesDonanteService) {
    this.notificacionesDonanteService = notificacionesDonanteService;
  }

  @GetMapping("/notificaciones")
  public String verNotificaciones(Model model) {
    model.addAttribute("notificaciones", notificacionesDonanteService.obtenerNotificaciones());
    model.addAttribute("titulo", "Tus Notificaciones");
    model.addAttribute("contenido", "donante/notificaciones");

    return "layout/base";
  }
}

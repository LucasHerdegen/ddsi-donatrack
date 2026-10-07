package com.donatrack.frontend.controllers;

import com.donatrack.frontend.services.EntidadesService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class EntidadesController {

  private final EntidadesService entidadesService;

  public EntidadesController(EntidadesService entidadesService) {
    this.entidadesService = entidadesService;
  }

  @GetMapping("/busqueda-entidades")
  public String verEntidades(
          @org.springframework.web.bind.annotation.RequestParam(required = false) String razonSocial,
          Model model) {
    model.addAttribute("usuarioNombre", "Messi");
    model.addAttribute("entidades", entidadesService.obtenerEntidades(razonSocial));
    model.addAttribute("titulo", "Entidades Beneficiarias");
    model.addAttribute("contenido", "entidades/busqueda");

    return "layout/base";
  }
}

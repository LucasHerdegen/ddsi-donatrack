package com.donatrack.frontend.controllers;

import com.donatrack.frontend.services.EntidadesDonanteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/donante")
public class EntidadesDonanteController {

  private final EntidadesDonanteService entidadesDonanteService;

  public EntidadesDonanteController(EntidadesDonanteService entidadesDonanteService) {
    this.entidadesDonanteService = entidadesDonanteService;
  }

  @GetMapping("/entidades")
  public String verEntidades(Model model) {
    model.addAttribute("usuarioNombre", "Messi");
    model.addAttribute("entidades", entidadesDonanteService.obtenerEntidades());
    model.addAttribute("titulo", "Entidades Beneficiarias");
    model.addAttribute("contenido", "donante/entidades");

    return "layout/base";
  }
}

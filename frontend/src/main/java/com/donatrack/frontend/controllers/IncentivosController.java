package com.donatrack.frontend.controllers;

import com.donatrack.frontend.services.IncentivosService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class IncentivosController {

  private final IncentivosService incentivosService;

  public IncentivosController(IncentivosService incentivosService) {
    this.incentivosService = incentivosService;
  }

  @GetMapping("/mis-incentivos")
  public String verIncentivos(Model model) {
    model.addAttribute("usuarioNombre", "Messi");
    model.addAttribute("categorias", incentivosService.obtenerCategorias());
    model.addAttribute("misiones", incentivosService.obtenerMisiones());
    model.addAttribute("insignias", incentivosService.obtenerInsignias());
    model.addAttribute("titulo", "Categorías y Misiones");
    model.addAttribute("contenido", "incentivos/mis-incentivos");

    return "layout/base";
  }
}

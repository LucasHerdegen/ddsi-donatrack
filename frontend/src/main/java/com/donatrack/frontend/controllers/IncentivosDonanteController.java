package com.donatrack.frontend.controllers;

import com.donatrack.frontend.services.IncentivosDonanteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/donante")
public class IncentivosDonanteController {

  private final IncentivosDonanteService incentivosDonanteService;

  public IncentivosDonanteController(IncentivosDonanteService incentivosDonanteService) {
    this.incentivosDonanteService = incentivosDonanteService;
  }

  @GetMapping("/incentivos")
  public String verIncentivos(Model model) {
    model.addAttribute("usuarioNombre", "Messi");
    model.addAttribute("categorias", incentivosDonanteService.obtenerCategorias());
    model.addAttribute("misiones", incentivosDonanteService.obtenerMisiones());
    model.addAttribute("insignias", incentivosDonanteService.obtenerInsignias());
    model.addAttribute("titulo", "Categorías y Misiones");
    model.addAttribute("contenido", "donante/incentivos");

    return "layout/base";
  }
}

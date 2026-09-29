package com.donatrack.frontend.controllers;

import com.donatrack.frontend.dto.vistas.ResultadoDonaciones;
import com.donatrack.frontend.services.DonacionesService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LandingController {

  private final DonacionesService donacionesService;

  public LandingController(DonacionesService donacionesService) {
    this.donacionesService = donacionesService;
  }

  @GetMapping("/")
  public String landing(Model model) {
    ResultadoDonaciones resultado = this.donacionesService.destacadasDelUltimoMes();

    model.addAttribute("titulo", "Inicio");
    model.addAttribute("destacadas", resultado.donaciones());
    model.addAttribute("datosDeEjemplo", resultado.datosDeEjemplo());

    return "landing";
  }
}

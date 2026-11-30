package com.donatrack.frontend.controllers;

import com.donatrack.frontend.config.JsonDeVista;
import com.donatrack.frontend.dto.vistas.ResultadoLanding;
import com.donatrack.frontend.services.DonacionesService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LandingController {

  private final DonacionesService donacionesService;
  private final JsonDeVista jsonDeVista;

  public LandingController(DonacionesService donacionesService, JsonDeVista jsonDeVista) {
    this.donacionesService = donacionesService;
    this.jsonDeVista = jsonDeVista;
  }

  @GetMapping("/")
  public String raiz() {
    return "redirect:/home";
  }

  @GetMapping("/home")
  public String landing(Model model) {
    ResultadoLanding landing = this.donacionesService.landing();

    model.addAttribute("titulo", "Inicio");
    model.addAttribute("destacadas", landing.destacadas());
    model.addAttribute("fotos", landing.fotos());
    model.addAttribute("marcadores", landing.marcadores());
    model.addAttribute("marcadoresJson", this.jsonDeVista.de(landing.marcadores()));
    model.addAttribute("datosDeEjemplo", landing.datosDeEjemplo());

    return "landing";
  }
}

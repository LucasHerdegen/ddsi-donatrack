package com.donatrack.frontend.controllers;

import com.donatrack.frontend.config.JsonDeVista;
import com.donatrack.frontend.dto.vistas.ResultadoMarcadores;
import com.donatrack.frontend.services.DonacionesService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DonacionesController {

  private final DonacionesService donacionesService;
  private final JsonDeVista jsonDeVista;

  public DonacionesController(DonacionesService donacionesService, JsonDeVista jsonDeVista) {
    this.donacionesService = donacionesService;
    this.jsonDeVista = jsonDeVista;
  }

  @GetMapping("/donaciones/mapa")
  public String mapa(Model model) {
    ResultadoMarcadores resultado = this.donacionesService.marcadores();

    model.addAttribute("titulo", "Mapa de donaciones entregadas");
    model.addAttribute("marcadores", resultado.marcadores());
    model.addAttribute("marcadoresJson", this.jsonDeVista.de(resultado.marcadores()));
    model.addAttribute("datosDeEjemplo", resultado.datosDeEjemplo());

    return "donaciones/mapa";
  }
}

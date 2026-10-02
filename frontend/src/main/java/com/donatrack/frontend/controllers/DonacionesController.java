package com.donatrack.frontend.controllers;

import com.donatrack.frontend.config.JsonDeVista;
import com.donatrack.frontend.dto.vistas.ResultadoMarcadores;
import com.donatrack.frontend.services.DonacionesService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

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

  @GetMapping("/mis-donaciones")
  public String verDonaciones(
      @RequestParam(required = false) Long estadoId,
      @RequestParam(required = false) Long categoriaId,
      @RequestParam(required = false) List<Long> subcategoriaIds,
      Model model) {

    model.addAttribute("usuarioNombre", "Messi");

    model.addAttribute("estados", donacionesService.obtenerEstados());
    model.addAttribute("categorias", donacionesService.obtenerCategorias());

    if (categoriaId != null) {
      model.addAttribute("subcategorias", donacionesService.obtenerSubcategorias(categoriaId));
    }

    var donaciones = donacionesService.obtenerDonacionesFiltradas(estadoId, categoriaId, subcategoriaIds);
    model.addAttribute("donaciones", donaciones);
    model.addAttribute("donacionesJson", jsonDeVista.de(donaciones));

    model.addAttribute("titulo", "Mis Donaciones");
    model.addAttribute("contenido", "donaciones/mis-donaciones");

    return "layout/base";
  }
}

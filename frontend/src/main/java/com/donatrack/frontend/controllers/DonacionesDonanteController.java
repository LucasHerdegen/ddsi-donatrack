package com.donatrack.frontend.controllers;

import com.donatrack.frontend.config.JsonDeVista;
import com.donatrack.frontend.services.DonacionesDonanteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/donante")
public class DonacionesDonanteController {

  private final DonacionesDonanteService donacionesDonanteService;
  private final JsonDeVista jsonDeVista;

  public DonacionesDonanteController(DonacionesDonanteService donacionesDonanteService, JsonDeVista jsonDeVista) {
    this.donacionesDonanteService = donacionesDonanteService;
    this.jsonDeVista = jsonDeVista;
  }

  @GetMapping("/donaciones")
  public String verDonaciones(
      @RequestParam(required = false) Long estadoId,
      @RequestParam(required = false) Long categoriaId,
      @RequestParam(required = false) List<Long> subcategoriaIds,
      Model model) {

    model.addAttribute("usuarioNombre", "Messi");

    model.addAttribute("estados", donacionesDonanteService.obtenerEstados());
    model.addAttribute("categorias", donacionesDonanteService.obtenerCategorias());

    if (categoriaId != null) {
      model.addAttribute("subcategorias", donacionesDonanteService.obtenerSubcategorias(categoriaId));
    }

    var donaciones = donacionesDonanteService.obtenerDonacionesFiltradas(estadoId, categoriaId, subcategoriaIds);
    model.addAttribute("donaciones", donaciones);
    model.addAttribute("donacionesJson", jsonDeVista.de(donaciones));

    model.addAttribute("titulo", "Mis Donaciones");
    model.addAttribute("contenido", "donante/donaciones");

    return "layout/base";
  }
}
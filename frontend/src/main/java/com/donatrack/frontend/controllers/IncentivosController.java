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
  public String verIncentivos(jakarta.servlet.http.HttpSession session, Model model) {
    com.donatrack.frontend.dto.vistas.SesionUsuario sesion = 
        (com.donatrack.frontend.dto.vistas.SesionUsuario) session.getAttribute(AuthController.ATRIBUTO_SESION);

    if (sesion == null) {
      return "redirect:/login";
    }

    model.addAttribute("usuarioNombre", sesion.username());
    model.addAttribute("categorias", incentivosService.obtenerCategorias(sesion));
    model.addAttribute("misiones", incentivosService.obtenerMisiones(sesion));
    model.addAttribute("insignias", incentivosService.obtenerInsignias(sesion));
    model.addAttribute("titulo", "Categorías y Misiones");
    model.addAttribute("contenido", "incentivos/mis-incentivos");

    return "layout/base";
  }
}

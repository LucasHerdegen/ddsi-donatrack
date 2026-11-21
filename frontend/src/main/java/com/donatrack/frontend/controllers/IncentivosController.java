package com.donatrack.frontend.controllers;

import com.donatrack.frontend.config.SeguridadUtil;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.services.IncentivosService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class IncentivosController {

  private final IncentivosService incentivosService;

  public IncentivosController(IncentivosService incentivosService) {
    this.incentivosService = incentivosService;
  }

  @GetMapping("/mis-incentivos")
  public String verIncentivos(HttpSession session, Model model) {
    SesionUsuario sesion = (SesionUsuario) session.getAttribute(AuthController.ATRIBUTO_SESION);

    if (sesion == null) {
      return "redirect:/login";
    }
    if (!SeguridadUtil.esDonante(session)) {
      return "redirect:/forbidden";
    }

    model.addAttribute("usuarioNombre", sesion.username());
    model.addAttribute("categorias", incentivosService.obtenerCategorias(sesion));
    model.addAttribute("misiones", incentivosService.obtenerMisiones(sesion));
    model.addAttribute("insignias", incentivosService.obtenerInsignias(sesion));
    model.addAttribute("titulo", "Mis Incentivos");
    model.addAttribute("contenido", "incentivos/mis-incentivos");

    return "layout/base";
  }
}

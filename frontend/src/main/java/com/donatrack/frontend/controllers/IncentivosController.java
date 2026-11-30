package com.donatrack.frontend.controllers;

import com.donatrack.frontend.config.SeguridadUtil;
import com.donatrack.frontend.dto.vistas.CategoriaDonanteDto;
import com.donatrack.frontend.dto.vistas.InsigniaDto;
import com.donatrack.frontend.dto.vistas.MisionDto;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.exceptions.BackendNoDisponibleException;
import com.donatrack.frontend.services.IncentivosService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class IncentivosController {

  private final IncentivosService incentivosService;

  public IncentivosController(IncentivosService incentivosService) {
    this.incentivosService = incentivosService;
  }

  @GetMapping("/mis-incentivos")
  public String verIncentivos(
      HttpSession session,
      @RequestParam(required = false) String tab,
      Model model) {
    SesionUsuario sesion = (SesionUsuario) session.getAttribute(AuthController.ATRIBUTO_SESION);

    if (sesion == null) {
      SeguridadUtil.marcarAdvertenciaLogin(session, AuthController.MENSAJE_REQUIERE_LOGIN);
      return "redirect:/login";
    }
    if (!SeguridadUtil.esDonante(session)) {
      return "redirect:/forbidden";
    }

    List<CategoriaDonanteDto> categorias = List.of();
    List<MisionDto> misiones = List.of();
    List<InsigniaDto> insignias = List.of();
    boolean insigniasVisibles = true;
    boolean servicioNoDisponible = false;

    try {
      categorias = incentivosService.obtenerCategorias(sesion);
      misiones = incentivosService.obtenerMisiones(sesion);
      insignias = incentivosService.obtenerInsignias(sesion);
      insigniasVisibles = incentivosService.obtenerVisibilidadInsignias(sesion).orElse(true);
    } catch (BackendNoDisponibleException ex) {
      servicioNoDisponible = true;
    }

    boolean todasMisionesCompletadas =
        !servicioNoDisponible && misiones.isEmpty() && !insignias.isEmpty();

    model.addAttribute("usuarioNombre", sesion.username());
    model.addAttribute("categorias", categorias);
    model.addAttribute("misiones", misiones);
    model.addAttribute("insignias", insignias);
    model.addAttribute("insigniasVisibles", insigniasVisibles);
    model.addAttribute("servicioNoDisponible", servicioNoDisponible);
    model.addAttribute("todasMisionesCompletadas", todasMisionesCompletadas);
    model.addAttribute("tabActiva", normalizarTab(tab));
    model.addAttribute("titulo", "Mis Incentivos");
    model.addAttribute("contenido", "incentivos/mis-incentivos");

    return "layout/base";
  }

  @PostMapping("/mis-incentivos/insignias/visibilidad")
  public String actualizarVisibilidadInsignias(
      HttpSession session,
      @RequestParam boolean visible,
      RedirectAttributes redirectAttributes) {
    SesionUsuario sesion = (SesionUsuario) session.getAttribute(AuthController.ATRIBUTO_SESION);
    if (sesion == null) {
      SeguridadUtil.marcarAdvertenciaLogin(session, AuthController.MENSAJE_REQUIERE_LOGIN);
      return "redirect:/login";
    }
    if (!SeguridadUtil.esDonante(session)) {
      return "redirect:/forbidden";
    }

    try {
      incentivosService.actualizarVisibilidadInsignias(sesion, visible);
      redirectAttributes.addFlashAttribute(
          "mensajeExito",
          visible
              ? "Tus insignias ahora son visibles en tu perfil público."
              : "Tus insignias ahora están ocultas del perfil público.");
    } catch (BackendNoDisponibleException ex) {
      redirectAttributes.addFlashAttribute(
          "mensajeError",
          "No pudimos actualizar la visibilidad de tus insignias en este momento.");
    }
    return "redirect:/mis-incentivos?tab=insignias";
  }

  private String normalizarTab(String tab) {
    if ("misiones".equalsIgnoreCase(tab)) {
      return "misiones";
    }
    if ("insignias".equalsIgnoreCase(tab)) {
      return "insignias";
    }
    return "categorias";
  }
}

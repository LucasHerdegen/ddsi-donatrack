package com.donatrack.frontend.controllers;

import com.donatrack.frontend.config.SeguridadUtil;
import com.donatrack.frontend.dto.vistas.NotificacionDto;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.services.NotificacionesService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class NotificacionesController {

  private final NotificacionesService notificacionesService;

  public NotificacionesController(NotificacionesService notificacionesService) {
    this.notificacionesService = notificacionesService;
  }

  @GetMapping({"/notificaciones", "/notificaciones/{id}"})
  public String verNotificaciones(
      @PathVariable(required = false) Long id,
      @RequestParam(value = "limite", required = false, defaultValue = "10") Integer limite,
      HttpSession session,
      Model model) {

    if (session == null) {
      return "redirect:/login";
    }

    SesionUsuario sesion = (SesionUsuario) session.getAttribute(AuthController.ATRIBUTO_SESION);
    if (sesion == null) {
      return "redirect:/login";
    }

    if (!SeguridadUtil.esDonante(session)) {
      return "redirect:/forbidden";
    }

    Long donanteId = sesion.id();
    List<NotificacionDto> todas = (donanteId != null)
        ? notificacionesService.obtenerNotificaciones(donanteId)
        : List.of();

    int totalNotificaciones = todas.size();
    long sinLeerCount = todas.stream().filter(n -> !n.leida()).count();
    int limiteEfectivo = (limite != null) ? limite : 10;
    List<NotificacionDto> visibles = (limiteEfectivo > 0 && limiteEfectivo < totalNotificaciones)
        ? todas.subList(0, limiteEfectivo)
        : todas;

    model.addAttribute("notificaciones", visibles);
    model.addAttribute("totalNotificaciones", totalNotificaciones);
    model.addAttribute("sinLeerCount", sinLeerCount);
    model.addAttribute("tieneNotificacionesSinLeer", sinLeerCount > 0);
    model.addAttribute("limite", limiteEfectivo);
    model.addAttribute("donanteId", donanteId);
    model.addAttribute("titulo", "Tus Notificaciones");
    model.addAttribute("contenido", "notificaciones/notificaciones");

    return "layout/base";
  }

  @PostMapping("/notificaciones/{id}/leer")
  public String marcarComoLeida(
      @PathVariable Long id,
      @RequestParam(value = "limite", required = false, defaultValue = "10") Integer limite,
      HttpSession session) {

    if (session == null || session.getAttribute(AuthController.ATRIBUTO_SESION) == null) {
      return "redirect:/login";
    }
    if (!SeguridadUtil.esDonante(session)) {
      return "redirect:/forbidden";
    }

    notificacionesService.marcarComoLeida(id);
    int limiteEfectivo = (limite != null) ? limite : 10;
    return "redirect:/notificaciones?limite=" + limiteEfectivo;
  }

  @PostMapping("/notificaciones/leer-todas")
  public String marcarTodasComoLeidas(
      @RequestParam(value = "limite", required = false, defaultValue = "10") Integer limite,
      HttpSession session) {

    if (session == null) {
      return "redirect:/login";
    }
    SesionUsuario sesion = (SesionUsuario) session.getAttribute(AuthController.ATRIBUTO_SESION);
    if (sesion == null) {
      return "redirect:/login";
    }
    if (!SeguridadUtil.esDonante(session)) {
      return "redirect:/forbidden";
    }

    if (sesion.id() != null) {
      notificacionesService.marcarTodasComoLeidas(sesion.id());
    }
    int limiteEfectivo = (limite != null) ? limite : 10;
    return "redirect:/notificaciones?limite=" + limiteEfectivo;
  }
}

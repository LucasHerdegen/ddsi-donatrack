package com.donatrack.frontend.controllers;

import com.donatrack.frontend.config.SeguridadUtil;
import com.donatrack.frontend.dto.vistas.NotificacionDto;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.exceptions.BackendNoDisponibleException;
import com.donatrack.frontend.services.NotificacionesService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestClientException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class NotificacionesController {

  private static final String ERROR_SERVICIO_NOTIFICACIONES =
      "El servicio de notificaciones no está disponible temporalmente. "
          + "Las notificaciones pendientes se mostrarán apenas se restablezca el servicio.";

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
      SeguridadUtil.marcarAdvertenciaLogin(session, AuthController.MENSAJE_REQUIERE_LOGIN);
      return "redirect:/login";
    }

    if (!SeguridadUtil.esDonante(session) && !SeguridadUtil.esAdmin(session)) {
      return "redirect:/forbidden";
    }

    Long donanteId = sesion.id();
    List<NotificacionDto> todas = List.of();
    boolean servicioNoDisponible = false;
    if (donanteId != null) {
      try {
        List<NotificacionDto> obtenidas = notificacionesService.obtenerNotificaciones(donanteId);
        todas = obtenidas != null ? obtenidas : List.of();
      } catch (BackendNoDisponibleException | RestClientException ex) {
        servicioNoDisponible = true;
        model.addAttribute("errorServicio", ERROR_SERVICIO_NOTIFICACIONES);
      }
    }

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
    model.addAttribute("servicioNoDisponible", servicioNoDisponible);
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
      HttpSession session,
      RedirectAttributes redirectAttributes) {

    if (session == null || session.getAttribute(AuthController.ATRIBUTO_SESION) == null) {
      SeguridadUtil.marcarAdvertenciaLogin(session, AuthController.MENSAJE_REQUIERE_LOGIN);
      return "redirect:/login";
    }
    if (!SeguridadUtil.esDonante(session) && !SeguridadUtil.esAdmin(session)) {
      return "redirect:/forbidden";
    }

    try {
      notificacionesService.marcarComoLeida(id);
      redirectAttributes.addFlashAttribute("mensajeExito", "Notificación marcada como leída.");
    } catch (BackendNoDisponibleException | RestClientException ex) {
      redirectAttributes.addFlashAttribute(
          "mensajeError",
          "No pudimos marcar la notificación como leída en este momento. "
              + "Probá nuevamente en unos instantes.");
    }
    int limiteEfectivo = (limite != null) ? limite : 10;
    return "redirect:/notificaciones?limite=" + limiteEfectivo;
  }

  @PostMapping("/notificaciones/leer-todas")
  public String marcarTodasComoLeidas(
      @RequestParam(value = "limite", required = false, defaultValue = "10") Integer limite,
      HttpSession session,
      RedirectAttributes redirectAttributes) {

    if (session == null) {
      return "redirect:/login";
    }
    SesionUsuario sesion = (SesionUsuario) session.getAttribute(AuthController.ATRIBUTO_SESION);
    if (sesion == null) {
      SeguridadUtil.marcarAdvertenciaLogin(session, AuthController.MENSAJE_REQUIERE_LOGIN);
      return "redirect:/login";
    }
    if (!SeguridadUtil.esDonante(session) && !SeguridadUtil.esAdmin(session)) {
      return "redirect:/forbidden";
    }

    if (sesion.id() != null) {
      try {
        notificacionesService.marcarTodasComoLeidas(sesion.id());
        redirectAttributes.addFlashAttribute(
            "mensajeExito", "Todas las notificaciones fueron marcadas como leídas.");
      } catch (BackendNoDisponibleException | RestClientException ex) {
        redirectAttributes.addFlashAttribute(
            "mensajeError",
            "No pudimos actualizar tus notificaciones en este momento. "
                + "Probá nuevamente en unos instantes.");
      }
    }
    int limiteEfectivo = (limite != null) ? limite : 10;
    return "redirect:/notificaciones?limite=" + limiteEfectivo;
  }
}

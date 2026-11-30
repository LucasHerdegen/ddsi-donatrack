package com.donatrack.frontend.controllers;

import com.donatrack.frontend.config.SeguridadUtil;
import com.donatrack.frontend.dto.api.logistica.RutaChoferApiDto;
import com.donatrack.frontend.exceptions.BackendNoDisponibleException;
import com.donatrack.frontend.services.ChoferService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/chofer")
public class ChoferController {

  private static final int MAX_MOTIVO_LENGTH = 500;

  private final ChoferService choferService;

  public ChoferController(ChoferService choferService) {
    this.choferService = choferService;
  }

  @GetMapping
  public String raiz() {
    return "redirect:/chofer/rutas";
  }

  @GetMapping("/rutas")
  public String verRutas(HttpSession session, Model model) {
    String redireccion = verificarAcceso(session);
    if (redireccion != null) {
      return redireccion;
    }

    List<RutaChoferApiDto> rutas = List.of();
    try {
      rutas = this.choferService.obtenerRutasDelDia();
    } catch (BackendNoDisponibleException | IllegalStateException e) {
      model.addAttribute("errorServicio", e.getMessage());
    }

    model.addAttribute("titulo", "Mis Rutas");
    model.addAttribute("rutas", rutas);
    model.addAttribute("contenido", "chofer/rutas");
    return "layout/base";
  }

  @PostMapping("/rutas/{entregaDiariaId}/iniciar")
  public String iniciarTraslado(
      HttpSession session,
      @PathVariable String entregaDiariaId,
      RedirectAttributes redirectAttributes) {
    String redireccion = verificarAcceso(session);
    if (redireccion != null) {
      return redireccion;
    }

    if (entregaDiariaId == null || entregaDiariaId.isBlank()) {
      redirectAttributes.addFlashAttribute(
          "mensajeError", "El identificador de la ruta es obligatorio.");
      return "redirect:/chofer/rutas";
    }

    try {
      this.choferService.iniciarTraslado(entregaDiariaId);
      redirectAttributes.addFlashAttribute(
          "mensajeExito",
          "Recorrido iniciado correctamente. Las donaciones pasaron a estado En traslado.");
    } catch (IllegalArgumentException | IllegalStateException | BackendNoDisponibleException e) {
      redirectAttributes.addFlashAttribute("mensajeError", e.getMessage());
    }

    return "redirect:/chofer/rutas";
  }

  @PostMapping("/entregas/{entregaId}/falla")
  public String registrarFalla(
      HttpSession session,
      @PathVariable Long entregaId,
      @RequestParam(name = "motivo", required = false) String motivo,
      RedirectAttributes redirectAttributes) {
    String redireccion = verificarAcceso(session);
    if (redireccion != null) {
      return redireccion;
    }

    if (motivo == null || motivo.isBlank()) {
      redirectAttributes.addFlashAttribute(
          "mensajeError", "El motivo de la entrega fallida es obligatorio.");
      return "redirect:/chofer/rutas";
    }

    String motivoLimpio = motivo.trim();
    if (motivoLimpio.length() > MAX_MOTIVO_LENGTH) {
      redirectAttributes.addFlashAttribute(
          "mensajeError", "El motivo no puede superar los 500 caracteres.");
      return "redirect:/chofer/rutas";
    }

    try {
      this.choferService.registrarFalla(entregaId, motivoLimpio);
      redirectAttributes.addFlashAttribute(
          "mensajeExito",
          "Entrega #" + entregaId + " marcada como fallida. Se notificó a las partes involucradas.");
    } catch (IllegalArgumentException | IllegalStateException | BackendNoDisponibleException e) {
      redirectAttributes.addFlashAttribute("mensajeError", e.getMessage());
    }

    return "redirect:/chofer/rutas";
  }

  @PostMapping("/entregas/{entregaId}/deposito")
  public String regresarDeposito(
      HttpSession session,
      @PathVariable Long entregaId,
      @RequestParam(name = "origen", required = false) String origen,
      RedirectAttributes redirectAttributes) {
    if (!SeguridadUtil.estaAutenticado(session)) {
      SeguridadUtil.marcarAdvertenciaLogin(session, AuthController.MENSAJE_REQUIERE_LOGIN);
      return "redirect:/login";
    }
    if (!SeguridadUtil.esAdmin(session)) {
      return "redirect:/forbidden";
    }

    String destinoRedirect = "disponibles".equalsIgnoreCase(origen)
        ? "redirect:/disponibles"
        : "redirect:/chofer/rutas";

    try {
      this.choferService.regresarDeposito(entregaId);
      redirectAttributes.addFlashAttribute(
          "mensajeExito",
          "Donación #"
              + entregaId
              + " confirmada de regreso en depósito. Ya queda disponible para replanificar.");
    } catch (IllegalArgumentException | IllegalStateException | BackendNoDisponibleException e) {
      redirectAttributes.addFlashAttribute("mensajeError", e.getMessage());
    }

    return destinoRedirect;
  }

  private String verificarAcceso(HttpSession session) {
    if (!SeguridadUtil.estaAutenticado(session)) {
      SeguridadUtil.marcarAdvertenciaLogin(session, AuthController.MENSAJE_REQUIERE_LOGIN);
      return "redirect:/login";
    }
    if (!SeguridadUtil.esChofer(session) && !SeguridadUtil.esAdmin(session)) {
      return "redirect:/forbidden";
    }
    return null;
  }
}

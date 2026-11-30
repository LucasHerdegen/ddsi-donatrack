package com.donatrack.frontend.controllers;

import com.donatrack.frontend.config.ExtractorMensajeError;
import com.donatrack.frontend.config.SeguridadUtil;
import com.donatrack.frontend.dto.api.logistica.CamionQuery;
import com.donatrack.frontend.dto.api.logistica.PaginaDeCamiones;
import com.donatrack.frontend.dto.vistas.CamionDto;
import com.donatrack.frontend.exceptions.BackendNoDisponibleException;
import com.donatrack.frontend.forms.CamionForm;
import com.donatrack.frontend.services.CamionesService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CamionController {

  private static final Logger log = LoggerFactory.getLogger(CamionController.class);
  private static final String SERVICIO_CAIDO =
      "No pudimos comunicarnos con el servicio de logística en este momento. "
          + "Probá nuevamente en unos instantes.";

  private final CamionesService camionesService;

  public CamionController(CamionesService camionesService) {
    this.camionesService = camionesService;
  }

  @GetMapping({"/camiones", "/admin/camiones"})
  public String obtenerCamiones(
      HttpSession session,
      @RequestParam(defaultValue = "1") String page,
      @RequestParam(defaultValue = "6") String size,
      @ModelAttribute("query") CamionQuery query,
      BindingResult bindingResult,
      Model model) {
    if (!SeguridadUtil.esAdmin(session)) {
      return "redirect:/forbidden";
    }

    model.addAttribute("titulo", "Camiones");

    CamionQuery queryFinal = query != null ? query : new CamionQuery();
    int paginaValida = parsearEntero(page, 1);
    int tamanoValido = parsearEntero(size, 6);
    queryFinal.setPage(paginaValida);
    queryFinal.setSize(tamanoValido);

    try {
      PaginaDeCamiones paginaCamiones = camionesService.obtenerCamiones(queryFinal);
      model.addAttribute("camiones", paginaCamiones.content());
      model.addAttribute("totalPages", paginaCamiones.totalPages());
    } catch (BackendNoDisponibleException | RestClientException ex) {
      log.warn("Error al consultar la flota de camiones: {}", ex.getMessage());
      model.addAttribute("errorServicio", SERVICIO_CAIDO);
      model.addAttribute("camiones", List.of());
      model.addAttribute("totalPages", 1);
    }

    model.addAttribute("currentPage", paginaValida);
    return "camiones/camiones";
  }

  private int parsearEntero(String valor, int valorPorDefecto) {
    if (valor == null || valor.trim().isEmpty()) {
      return valorPorDefecto;
    }
    String limpio = valor.replace("__", "").trim();
    try {
      int parsed = Integer.parseInt(limpio);
      return parsed < 1 ? valorPorDefecto : parsed;
    } catch (NumberFormatException e) {
      return valorPorDefecto;
    }
  }

  @GetMapping("/camiones/{camionId}")
  public String obtenerCamion(
      HttpSession session,
      @PathVariable String camionId,
      Model model,
      RedirectAttributes redirectAttributes) {
    if (!SeguridadUtil.esAdmin(session)) {
      return "redirect:/forbidden";
    }

    try {
      CamionDto camionDto = camionesService.obtenerCamion(camionId);
      if (camionDto == null) {
        redirectAttributes.addFlashAttribute(
            "mensajeError", "No se encontró el camión solicitado.");
        return "redirect:/camiones";
      }

      model.addAttribute("titulo", "Modificar Camión");
      model.addAttribute("camionId", camionId);
      model.addAttribute("camion", camionDto);
      return "camiones/camion";
    } catch (BackendNoDisponibleException | RestClientException ex) {
      log.warn("Error consultando camión {}: {}", camionId, ex.getMessage());
      redirectAttributes.addFlashAttribute("mensajeError", SERVICIO_CAIDO);
      return "redirect:/camiones";
    }
  }

  @GetMapping("/camiones/nuevo")
  public String obtenerFormularioCreacionCamion(HttpSession session, Model model) {
    if (!SeguridadUtil.esAdmin(session)) {
      return "redirect:/forbidden";
    }

    model.addAttribute("titulo", "Nuevo Camión");
    model.addAttribute("camionId", null);
    model.addAttribute("camion", new CamionForm());

    return "camiones/camion";
  }

  @PostMapping("/camiones")
  public String crearCamion(
      HttpSession session,
      @Valid @ModelAttribute("camion") CamionForm camionForm,
      BindingResult bindingResult,
      Model model,
      RedirectAttributes redirectAttributes) {
    if (!SeguridadUtil.esAdmin(session)) {
      return "redirect:/forbidden";
    }

    if (bindingResult.hasErrors()) {
      model.addAttribute("titulo", "Nuevo Camión");
      model.addAttribute("camionId", null);
      return "camiones/camion";
    }

    try {
      camionesService.crearCamion(camionForm);
      redirectAttributes.addFlashAttribute(
          "mensajeExito", "Camión registrado correctamente.");
      return "redirect:/camiones";
    } catch (RestClientResponseException ex) {
      log.warn("Error HTTP {} al crear camión: {}", ex.getStatusCode().value(), ex.getMessage());
      model.addAttribute(
          "mensajeError",
          ExtractorMensajeError.extraer(
              ex, "No se pudo registrar el camión. Verificá los datos e intentá nuevamente."));
      model.addAttribute("titulo", "Nuevo Camión");
      model.addAttribute("camionId", null);
      return "camiones/camion";
    } catch (BackendNoDisponibleException | RestClientException ex) {
      log.warn("Error al crear camión: {}", ex.getMessage());
      model.addAttribute("mensajeError", SERVICIO_CAIDO);
      model.addAttribute("titulo", "Nuevo Camión");
      model.addAttribute("camionId", null);
      return "camiones/camion";
    }
  }

  @PutMapping("/camiones/{camionId}")
  public String modificarCamion(
      HttpSession session,
      @PathVariable String camionId,
      @Valid @ModelAttribute("camion") CamionForm camionForm,
      BindingResult bindingResult,
      Model model,
      RedirectAttributes redirectAttributes) {
    if (!SeguridadUtil.esAdmin(session)) {
      return "redirect:/forbidden";
    }

    if (bindingResult.hasErrors()) {
      model.addAttribute("titulo", "Modificar Camión");
      model.addAttribute("camionId", camionId);
      return "camiones/camion";
    }

    try {
      camionesService.modificarCamion(camionId, camionForm);
      redirectAttributes.addFlashAttribute(
          "mensajeExito", "Camión actualizado correctamente.");
      return "redirect:/camiones";
    } catch (RestClientResponseException ex) {
      log.warn(
          "Error HTTP {} al modificar camión {}: {}",
          ex.getStatusCode().value(),
          camionId,
          ex.getMessage());
      model.addAttribute(
          "mensajeError",
          ExtractorMensajeError.extraer(
              ex, "No se pudo actualizar el camión. Verificá los datos e intentá nuevamente."));
      model.addAttribute("titulo", "Modificar Camión");
      model.addAttribute("camionId", camionId);
      return "camiones/camion";
    } catch (BackendNoDisponibleException | RestClientException ex) {
      log.warn("Error al modificar camión {}: {}", camionId, ex.getMessage());
      model.addAttribute("mensajeError", SERVICIO_CAIDO);
      model.addAttribute("titulo", "Modificar Camión");
      model.addAttribute("camionId", camionId);
      return "camiones/camion";
    }
  }

  @DeleteMapping("/camiones/{camionId}")
  public String eliminarCamion(
      HttpSession session,
      @PathVariable String camionId,
      RedirectAttributes redirectAttributes) {
    if (!SeguridadUtil.esAdmin(session)) {
      return "redirect:/forbidden";
    }

    try {
      camionesService.eliminarCamion(camionId);
      redirectAttributes.addFlashAttribute(
          "mensajeExito", "Camión eliminado correctamente.");
    } catch (RestClientResponseException ex) {
      log.warn(
          "Error HTTP {} al eliminar camión {}: {}",
          ex.getStatusCode().value(),
          camionId,
          ex.getMessage());
      redirectAttributes.addFlashAttribute(
          "mensajeError",
          ExtractorMensajeError.extraer(
              ex, "No se pudo eliminar el camión en este momento."));
    } catch (BackendNoDisponibleException | RestClientException ex) {
      log.warn("Error al eliminar camión {}: {}", camionId, ex.getMessage());
      redirectAttributes.addFlashAttribute("mensajeError", SERVICIO_CAIDO);
    }

    return "redirect:/camiones";
  }

  @PostMapping({"/camiones/planificaciones", "/admin/camiones/planificaciones"})
  public String planificarRutas(HttpSession session, RedirectAttributes redirectAttributes) {
    if (!SeguridadUtil.esAdmin(session)) {
      return "redirect:/forbidden";
    }

    try {
      camionesService.planificarRutas();
      redirectAttributes.addFlashAttribute(
          "mensajeExito",
          "La solicitud de asignación de rutas fue aceptada "
              + "y se está procesando en segundo plano.");
    } catch (RestClientResponseException ex) {
      log.warn("Error HTTP al planificar rutas: {}", ex.getMessage());
      redirectAttributes.addFlashAttribute(
          "mensajeError",
          "Error al solicitar la asignación de rutas: "
              + ExtractorMensajeError.extraer(ex, "HTTP " + ex.getStatusCode().value()));
    } catch (BackendNoDisponibleException | RestClientException ex) {
      log.warn("Error de servicio al planificar rutas: {}", ex.getMessage());
      redirectAttributes.addFlashAttribute(
          "mensajeError",
          "Error al solicitar la asignación de rutas: " + SERVICIO_CAIDO);
    } catch (Exception e) {
      log.warn("Error inesperado al planificar rutas: {}", e.getMessage());
      redirectAttributes.addFlashAttribute(
          "mensajeError",
          "Error al solicitar la asignación de rutas: " + e.getMessage());
    }

    return "redirect:/camiones";
  }
}

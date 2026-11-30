package com.donatrack.frontend.controllers;

import com.donatrack.frontend.dto.api.donaciones.EntidadBeneficiariaDto;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.exceptions.BackendNoDisponibleException;
import com.donatrack.frontend.services.EntidadesService;
import jakarta.servlet.http.HttpSession;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestClientException;

@Controller
public class EntidadesController {

  private static final Logger log = LoggerFactory.getLogger(EntidadesController.class);
  private static final int DEFAULT_PAGE = 1;
  private static final int DEFAULT_SIZE = 6;

  private final EntidadesService entidadesService;

  public EntidadesController(EntidadesService entidadesService) {
    this.entidadesService = entidadesService;
  }

  @GetMapping("/busqueda-entidades")
  public String verEntidades(
      @RequestParam(required = false) String razonSocial,
      @RequestParam(defaultValue = "1") String page,
      @RequestParam(defaultValue = "6") String size,
      HttpSession session,
      Model model) {

    if (session != null) {
      SesionUsuario sesion = (SesionUsuario) session.getAttribute(AuthController.ATRIBUTO_SESION);
      if (sesion != null) {
        model.addAttribute("usuarioNombre", sesion.username());
      }
    }

    int paginaValida = parsearEntero(page, DEFAULT_PAGE);
    int tamanoValido = parsearEntero(size, DEFAULT_SIZE);

    List<EntidadBeneficiariaDto> todas;
    try {
      todas = entidadesService.obtenerEntidades(razonSocial);
    } catch (BackendNoDisponibleException | RestClientException ex) {
      log.warn("No se pudieron consultar entidades beneficiarias: {}", ex.getMessage());
      todas = List.of();
      model.addAttribute(
          "errorServicio",
          "No pudimos cargar las entidades beneficiarias en este momento. "
              + "Probá nuevamente en unos instantes.");
    }
    int totalElements = todas.size();
    int totalPages = Math.max(1, (int) Math.ceil((double) totalElements / tamanoValido));

    if (paginaValida > totalPages && totalElements > 0) {
      paginaValida = totalPages;
    }

    int fromIndex = Math.min((paginaValida - 1) * tamanoValido, totalElements);
    int toIndex = Math.min(fromIndex + tamanoValido, totalElements);
    List<EntidadBeneficiariaDto> entidadesPaginadas = todas.subList(fromIndex, toIndex);

    String queryParam = (razonSocial != null && !razonSocial.trim().isEmpty())
        ? "&razonSocial=" + URLEncoder.encode(razonSocial.trim(), StandardCharsets.UTF_8)
        : "";

    String urlTemplate = "/busqueda-entidades?size=" + tamanoValido + queryParam + "&page=__PAGE__";

    model.addAttribute("entidades", entidadesPaginadas);
    model.addAttribute("currentPage", paginaValida);
    model.addAttribute("totalPages", totalPages);
    model.addAttribute("totalElements", totalElements);
    model.addAttribute("size", tamanoValido);
    model.addAttribute("razonSocial", razonSocial != null ? razonSocial.trim() : "");
    model.addAttribute("urlTemplate", urlTemplate);
    model.addAttribute("titulo", "Entidades Beneficiarias");
    model.addAttribute("contenido", "entidades/busqueda");

    return "layout/base";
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
}

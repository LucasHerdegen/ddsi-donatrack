package com.donatrack.frontend.controllers;

import com.donatrack.frontend.config.SeguridadUtil;
import com.donatrack.frontend.dto.api.donaciones.DonanteQuery;
import com.donatrack.frontend.dto.api.donaciones.PaginaDeDonantes;
import com.donatrack.frontend.dto.vistas.DonanteDto;
import com.donatrack.frontend.dto.vistas.MetricasDonanteDto;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.exceptions.BackendNoDisponibleException;
import com.donatrack.frontend.services.DonanteService;
import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestClientException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class DonanteController {

  private static final Logger log = LoggerFactory.getLogger(DonanteController.class);

  private final DonanteService donanteService;

  public DonanteController(DonanteService donanteService) {
    this.donanteService = donanteService;
  }

  @GetMapping("/donantes")
  public String obtenerVistaDonantes(
      HttpSession session,
      @RequestParam(defaultValue = "1") String page,
      @RequestParam(defaultValue = "6") String size,
      @RequestParam(value = "seleccionadoId", required = false) Long seleccionadoId,
      @ModelAttribute("query") DonanteQuery query,
      BindingResult bindingResult,
      Model model) {
    if (!SeguridadUtil.estaAutenticado(session)) {
      SeguridadUtil.marcarAdvertenciaLogin(session, AuthController.MENSAJE_REQUIERE_LOGIN);
      return "redirect:/login";
    }
    if (!SeguridadUtil.esAdmin(session)) {
      return "redirect:/forbidden";
    }

    model.addAttribute("titulo", "Donantes");

    DonanteQuery queryFinal = query != null ? query : new DonanteQuery();

    int paginaValida = parsearEntero(page, 1);
    int tamanoValido = parsearEntero(size, 6);
    queryFinal.setPage(paginaValida);
    queryFinal.setSize(tamanoValido);

    Long idSeleccionado = resolverIdSeleccionado(seleccionadoId, model);

    try {
      PaginaDeDonantes paginaDonantes = donanteService.obtenerDontantes(queryFinal);
      List<DonanteDto> listaDonantes = new ArrayList<>(paginaDonantes.content());

      if (idSeleccionado != null) {
        aplicarSeleccionDonante(listaDonantes, idSeleccionado);
      }

      model.addAttribute("donantes", List.copyOf(listaDonantes));
      model.addAttribute("totalPages", paginaDonantes.totalPages());
      model.addAttribute("seleccionadoId", idSeleccionado);
    } catch (BackendNoDisponibleException | RestClientException ex) {
      log.warn("No se pudieron cargar donantes: {}", ex.getMessage());
      model.addAttribute(
          "errorServicio",
          "No pudimos comunicarnos con el servicio de donaciones en este momento. "
              + "Probá nuevamente en unos instantes.");
      model.addAttribute("donantes", List.of());
      model.addAttribute("totalPages", 1);
      model.addAttribute("seleccionadoId", idSeleccionado);
    }
    model.addAttribute("currentPage", paginaValida);

    return "donantes/donantes";
  }

  private Long resolverIdSeleccionado(Long seleccionadoId, Model model) {
    if (seleccionadoId != null) {
      return seleccionadoId;
    }
    if (model.containsAttribute("seleccionadoId")) {
      Object attr = model.getAttribute("seleccionadoId");
      if (attr instanceof Long l) {
        return l;
      }
      if (attr instanceof Number n) {
        return n.longValue();
      }
      if (attr instanceof String s && !s.isBlank()) {
        try {
          return Long.parseLong(s.trim());
        } catch (NumberFormatException ignored) {
          return null;
        }
      }
    }
    return null;
  }

  private void aplicarSeleccionDonante(List<DonanteDto> listaDonantes, Long idSeleccionado) {
    DonanteDto encontrado = listaDonantes.stream()
        .filter(d -> d.id() != null && d.id().equals(idSeleccionado))
        .findFirst()
        .orElse(null);

    if (encontrado != null) {
      listaDonantes.remove(encontrado);
      listaDonantes.add(0, encontrado);
    } else {
      try {
        DonanteDto donanteSeleccionado = donanteService.obtenerDonantePorId(idSeleccionado);
        if (donanteSeleccionado != null) {
          listaDonantes.add(0, donanteSeleccionado);
        }
      } catch (Exception ex) {
        log.warn("No se pudo obtener el donante seleccionado {}: {}",
            idSeleccionado, ex.getMessage());
      }
    }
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

  @PostMapping("/donantes/importar")
  public String importarDonantes(
      HttpSession session,
      @RequestParam("file") MultipartFile file,
      RedirectAttributes redirectAttributes) {
    if (!SeguridadUtil.estaAutenticado(session)) {
      SeguridadUtil.marcarAdvertenciaLogin(session, AuthController.MENSAJE_REQUIERE_LOGIN);
      return "redirect:/login";
    }
    if (!SeguridadUtil.esAdmin(session)) {
      return "redirect:/forbidden";
    }

    try {
      donanteService.importarDonantesPorCsv(file);
      redirectAttributes.addFlashAttribute(
          "mensajeExito",
          "El archivo CSV se envió a procesar correctamente. "
              + "Los donantes se irán incorporando progresivamente en segundo plano.");
    } catch (IllegalArgumentException e) {
      redirectAttributes.addFlashAttribute("mensajeError", e.getMessage());
    } catch (Exception e) {
      redirectAttributes.addFlashAttribute(
          "mensajeError",
          "No se pudo importar el archivo CSV en este momento. "
              + "Verificá el archivo e intentá nuevamente.");
    }

    return "redirect:/donantes";
  }

  @GetMapping("/donantes/{donanteId}")
  public String obtenerVistaDonante(
      HttpSession session,
      @PathVariable Long donanteId,
      @RequestParam(required = false) String origen,
      @RequestParam(required = false) Long anio,
      @RequestParam(required = false) Long mes,
      Model model,
      RedirectAttributes redirectAttributes) {
    if (!SeguridadUtil.estaAutenticado(session)) {
      SeguridadUtil.marcarAdvertenciaLogin(session, AuthController.MENSAJE_REQUIERE_LOGIN);
      return "redirect:/login";
    }
    if (!SeguridadUtil.esAdmin(session)) {
      return "redirect:/forbidden";
    }

    DonanteDto donante = donanteService.obtenerDonantePorId(donanteId);
    if (donante == null) {
      redirectAttributes.addFlashAttribute(
          "mensajeError", "No se encontró el perfil del donante solicitado.");
      return "redirect:/donantes";
    }

    Optional<MetricasDonanteDto> metricas = donanteService.buscarMetricasDeDonante(donanteId);

    String volverUrl = "/donantes";
    String volverTexto = "Volver al directorio";
    if ("rankings".equalsIgnoreCase(origen)) {
      volverTexto = "Volver al ranking";
      if (anio != null && mes != null && mes >= 1 && mes <= 12) {
        volverUrl = "/rankings?anio=" + anio + "&mes=" + mes;
      } else {
        volverUrl = "/rankings";
      }
    }

    model.addAttribute("titulo", "Perfil Donante");
    model.addAttribute("datos_usuario", donante);
    model.addAttribute("metricasDisponibles", metricas.isPresent());
    model.addAttribute("datos_incentivos", metricas.orElse(null));
    model.addAttribute("volverUrl", volverUrl);
    model.addAttribute("volverTexto", volverTexto);

    return "donantes/perfil";
  }

  @GetMapping("/mi-impacto")
  public String obtenerVistaMiImpacto(HttpSession session, Model model) {
    SesionUsuario sesion = (SesionUsuario) session.getAttribute(AuthController.ATRIBUTO_SESION);
    if (sesion == null) {
      SeguridadUtil.marcarAdvertenciaLogin(session, AuthController.MENSAJE_REQUIERE_LOGIN);
      return "redirect:/login";
    }
    if (!SeguridadUtil.esDonante(session)) {
      return "redirect:/forbidden";
    }

    Optional<MetricasDonanteDto> metricas = donanteService.buscarMetricasDeDonante(sesion.id());
    String nombreSaludo = donanteService.obtenerMiPerfil()
        .map(DonanteDto::nombreParaSaludo)
        .filter(nombre -> nombre != null && !nombre.isBlank())
        .orElse(sesion.username());

    model.addAttribute("titulo", "Mi Impacto");
    model.addAttribute("usuarioNombre", nombreSaludo);
    model.addAttribute("metricasDisponibles", metricas.isPresent());
    model.addAttribute("datos_incentivos", metricas.orElse(null));
    model.addAttribute("contenido", "donantes/mi-impacto");

    return "layout/base";
  }
}

package com.donatrack.frontend.controllers;

import com.donatrack.frontend.config.SeguridadUtil;
import com.donatrack.frontend.config.StringToLongConverter;
import com.donatrack.frontend.dto.api.incentivos.RankingQuery;
import com.donatrack.frontend.dto.vistas.DonanteRankingDto;
import com.donatrack.frontend.dto.vistas.RankingExistenteDto;
import com.donatrack.frontend.exceptions.BackendNoDisponibleException;
import com.donatrack.frontend.services.CalculoRankingService;
import com.donatrack.frontend.services.RankingService;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class RankingController {

  private static final String ERROR_SERVICIO_INCENTIVOS =
      "El servicio de estadísticas y ranking no se encuentra disponible temporalmente. "
          + "Probá nuevamente en unos instantes.";

  private final RankingService rankingService;
  private final StringToLongConverter stringToLongConverter;
  private final CalculoRankingService calculoRankingService;

  public RankingController(
      RankingService rankingService,
      StringToLongConverter stringToLongConverter,
      CalculoRankingService calculoRankingService) {
    this.rankingService = rankingService;
    this.stringToLongConverter = stringToLongConverter;
    this.calculoRankingService = calculoRankingService;
  }

  @PostMapping("/rankings/calcular")
  public String calcularRanking(HttpSession session, RedirectAttributes redirectAttributes) {
    if (!SeguridadUtil.esAdmin(session)) {
      return "redirect:/forbidden";
    }

    LocalDate hoy = LocalDate.now();
    try {
      calculoRankingService.calcular(hoy.getYear(), hoy.getMonthValue());
      redirectAttributes.addFlashAttribute(
          "mensajeExito",
          "Ranking de " + hoy.getMonthValue() + "/" + hoy.getYear() + " calculado.");
    } catch (BackendNoDisponibleException e) {
      redirectAttributes.addFlashAttribute(
          "mensajeError",
          "No se pudo calcular el ranking en este momento. Probá de nuevo en unos minutos.");
    }
    redirectAttributes.addAttribute("anio", hoy.getYear());
    redirectAttributes.addAttribute("mes", hoy.getMonthValue());
    return "redirect:/rankings";
  }

  @GetMapping("/rankings")
  public String obtenerVistaRanking(
      HttpSession session,
      @RequestParam(required = false) Long mes,
      @RequestParam(required = false) Long anio,
      @RequestParam(defaultValue = "1") String page,
      Model model) {

    if (!SeguridadUtil.esAdmin(session)) {
      return "redirect:/forbidden";
    }

    Long pageParsed = stringToLongConverter.convert(page);
    long paginaValida = (pageParsed == null || pageParsed < 1) ? 1L : pageParsed;

    List<RankingExistenteDto> rankingsExistentes;
    boolean servicioNoDisponible = false;
    try {
      List<RankingExistenteDto> obtenidos = rankingService.obtenerRankingsExistentes();
      rankingsExistentes = obtenidos != null ? obtenidos : List.of();
    } catch (BackendNoDisponibleException e) {
      rankingsExistentes = List.of();
      servicioNoDisponible = true;
      model.addAttribute("errorServicio", ERROR_SERVICIO_INCENTIVOS);
    }

    List<DonanteRankingDto> donantes = List.of();
    int totalPages = 1;

    boolean mesInvalido = mes != null && (mes < 1 || mes > 12);
    model.addAttribute("mesInvalido", mesInvalido);
    if (mesInvalido) {
      model.addAttribute("mensajeError", "Elegí un mes entre 1 y 12");
    } else if (!servicioNoDisponible && !rankingsExistentes.isEmpty()) {
      if (anio == null) {
        anio = (long) rankingsExistentes.get(0).anio();
      }
      if (mes == null) {
        mes = (long) rankingsExistentes.get(0).mes();
      }

      RankingQuery query = RankingQuery.builder()
          .page((int) paginaValida)
          .size(6)
          .build();
      try {
        Page<DonanteRankingDto> rankingPage = rankingService.obtenerRanking(anio, mes, query);
        donantes = rankingPage != null ? rankingPage.getContent() : List.of();
        totalPages = (rankingPage != null && rankingPage.getTotalPages() > 0)
            ? rankingPage.getTotalPages()
            : 1;
      } catch (BackendNoDisponibleException e) {
        servicioNoDisponible = true;
        model.addAttribute("errorServicio", ERROR_SERVICIO_INCENTIVOS);
      }
    }

    model.addAttribute("titulo", "Ranking de Donantes");
    model.addAttribute("servicioNoDisponible", servicioNoDisponible);
    model.addAttribute("donante", donantes);
    model.addAttribute("currentPage", paginaValida);
    model.addAttribute("totalPages", totalPages);
    model.addAttribute("mes", mes);
    model.addAttribute("anio", anio);
    model.addAttribute("rankingsExistentes", rankingsExistentes);

    return "ranking/ranking";
  }
}

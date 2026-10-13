package com.donatrack.frontend.controllers;

import com.donatrack.frontend.config.JsonDeVista;
import com.donatrack.frontend.dto.api.donaciones.ComandoTransicion;
import com.donatrack.frontend.dto.api.donaciones.TipoEstadoDonacion;
import com.donatrack.frontend.dto.vistas.ResultadoMarcadores;
import com.donatrack.frontend.services.DonacionService;
import com.donatrack.frontend.services.DonacionesService;
import com.donatrack.frontend.services.DonanteService;
import com.donatrack.frontend.forms.DonacionForm;
import com.donatrack.frontend.forms.BienForm;
import com.donatrack.frontend.forms.AsignacionForm;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import org.springframework.data.domain.Page;
import com.donatrack.frontend.dto.api.donaciones.DonacionSegmentadaDto;
import java.util.List;

@Controller
public class DonacionesController {

  private final DonacionService donacionService;
  private final DonacionesService donacionesService;
  private final JsonDeVista jsonDeVista;

  private final DonanteService donanteService;

  public DonacionesController(DonacionesService donacionesService, JsonDeVista jsonDeVista, DonacionService donacionService, DonanteService donanteService) {
    this.donacionesService = donacionesService;
    this.jsonDeVista = jsonDeVista;
    this.donacionService = donacionService;
    this.donanteService = donanteService;
  }

  @GetMapping("/donaciones/mapa")
  public String mapa(Model model) {
    ResultadoMarcadores resultado = this.donacionesService.marcadores();

    model.addAttribute("titulo", "Mapa de donaciones entregadas");
    model.addAttribute("marcadores", resultado.marcadores());
    model.addAttribute("marcadoresJson", this.jsonDeVista.de(resultado.marcadores()));
    model.addAttribute("datosDeEjemplo", resultado.datosDeEjemplo());

    return "donaciones/mapa";
  }

  @GetMapping("/mis-donaciones")
  public String verDonaciones(
      @RequestParam(required = false) Long estadoId,
      @RequestParam(required = false) Long categoriaId,
      @RequestParam(required = false) List<Long> subcategoriaIds,
      jakarta.servlet.http.HttpSession session,
      Model model) {

    com.donatrack.frontend.dto.vistas.SesionUsuario sesion = 
        (com.donatrack.frontend.dto.vistas.SesionUsuario) session.getAttribute(AuthController.ATRIBUTO_SESION);

    if (sesion == null) {
      return "redirect:/login";
    }

    model.addAttribute("usuarioNombre", sesion.username());

    model.addAttribute("estados", donacionesService.obtenerEstados());
    model.addAttribute("categorias", donacionesService.obtenerCategorias());

    if (categoriaId != null) {
      model.addAttribute("subcategorias", donacionesService.obtenerSubcategorias(categoriaId));
    }

    var donaciones = donacionesService.obtenerDonacionesFiltradas(estadoId, categoriaId, subcategoriaIds, sesion);
    model.addAttribute("donaciones", donaciones);
    model.addAttribute("donacionesJson", jsonDeVista.de(donaciones));

    model.addAttribute("titulo", "Mis Donaciones");
    model.addAttribute("contenido", "donaciones/mis-donaciones");

    return "layout/base";
  }

  @GetMapping("/donaciones/nuevo/{donanteId}")
  public String obtenerFormularioCreacionDonacion(@PathVariable Long donanteId, Model model)
  {
    DonacionForm form = new DonacionForm();
    form.setDonanteId(donanteId);
    form.getBienes().add(new BienForm());

    model.addAttribute("donacion", form);
    model.addAttribute("todasSubcategorias", donacionesService.obtenerTodasSubcategorias());
    model.addAttribute("donante", donanteService.obtenerDonantePorId(donanteId));

    return "donaciones/donacion";
  }

  @PostMapping("/donaciones")
  public String crearDonacion(@ModelAttribute DonacionForm donacionForm)
  {
    donacionService.crearDonacion(donacionForm);

    return "redirect:/disponibles";
  }

  @GetMapping("/asignaciones/{donacionSegmentadaId}")
  public String obtenerVistaRankingAlgoritmos(
          @PathVariable Long donacionSegmentadaId,
          Model model)
  {
    model.addAttribute("titulo", "Ranking de Algoritmos");
    model.addAttribute("donacionSegmentadaId", donacionSegmentadaId);
    model.addAttribute("rankings", donacionService.obtenerRankingAlgoritmos(donacionSegmentadaId));

    return "donaciones/fragments/ranking-algoritmos";
  }

  @GetMapping("/disponibles")
  public String obtenerVistaDonacionesDisponibles(
          @RequestParam(defaultValue = "1", name = "page") Long pagina,
          Model model
  ){
    Page<DonacionSegmentadaDto> donacionesPage = donacionService.obtenerDonacionesEnDeposito(pagina);
    List<DonacionSegmentadaDto> donaciones = donacionesPage != null ? donacionesPage.getContent() : List.of();
    int totalPages = (donacionesPage != null && donacionesPage.getTotalPages() > 0) ? donacionesPage.getTotalPages() : 1;

    model.addAttribute("titulo", "Donaciones Disponibles en Depósito");
    model.addAttribute("donaciones", donaciones);
    model.addAttribute("totalPages", totalPages);
    model.addAttribute("currentPage", pagina);

    return "donaciones/disponibles";
  }

  @PostMapping("/donaciones/{id}/vencer")
  public String marcarDonacionVencida(@PathVariable Long id) {
      donacionService.cambiarEstado(id, ComandoTransicion.VENCER);
      return "redirect:/disponibles";
  }

  @PostMapping("/asignaciones")
  public String asignarDonacion(@ModelAttribute AsignacionForm asignacionForm) {
      donacionService.asignarDonacion(asignacionForm);
      donacionService.cambiarEstado(asignacionForm.getDonacionId(), ComandoTransicion.ASIGNAR);
      return "redirect:/disponibles";
  }

  @PostMapping("/asignaciones/ejecucion")
  public String ejecutarAsignacion() {
      donacionService.ejecutarAsignacion();
      return "redirect:/disponibles";
  }
}

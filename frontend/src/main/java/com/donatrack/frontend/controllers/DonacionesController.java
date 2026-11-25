package com.donatrack.frontend.controllers;

import com.donatrack.frontend.config.ExtractorMensajeError;
import com.donatrack.frontend.config.JsonDeVista;
import com.donatrack.frontend.config.SeguridadUtil;
import com.donatrack.frontend.config.StringToLongConverter;
import com.donatrack.frontend.config.ValidadorImagenUtil;
import com.donatrack.frontend.dto.api.donaciones.ComandoTransicion;
import com.donatrack.frontend.dto.api.donaciones.DonacionSegmentadaDto;
import com.donatrack.frontend.dto.vistas.DonanteDto;
import com.donatrack.frontend.dto.vistas.PaginaDonacionesFiltradasDto;
import com.donatrack.frontend.dto.vistas.RankingNecesidadesDto;
import com.donatrack.frontend.dto.vistas.ResultadoMarcadores;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.dto.vistas.SubcategoriaDto;
import com.donatrack.frontend.exceptions.BackendNoDisponibleException;
import com.donatrack.frontend.exceptions.DemasiadasSolicitudesException;
import com.donatrack.frontend.forms.AsignacionForm;
import com.donatrack.frontend.forms.BienForm;
import com.donatrack.frontend.forms.DonacionForm;
import com.donatrack.frontend.services.DonacionService;
import com.donatrack.frontend.services.DonacionesService;
import com.donatrack.frontend.services.DonanteService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.io.IOException;
import java.text.Normalizer;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class DonacionesController {

  private static final Logger log = LoggerFactory.getLogger(DonacionesController.class);
  private static final int DEFAULT_MIS_DONACIONES_PAGE = 1;
  private static final int DEFAULT_MIS_DONACIONES_SIZE = 10;
  private static final Set<Integer> TAMANOS_PERMITIDOS_MIS_DONACIONES = Set.of(10, 20, 50);

  private final DonacionService donacionService;
  private final DonacionesService donacionesService;
  private final JsonDeVista jsonDeVista;
  private final DonanteService donanteService;
  private final StringToLongConverter stringToLongConverter;

  public DonacionesController(
      DonacionesService donacionesService,
      JsonDeVista jsonDeVista,
      DonacionService donacionService,
      DonanteService donanteService,
      StringToLongConverter stringToLongConverter) {
    this.donacionesService = donacionesService;
    this.jsonDeVista = jsonDeVista;
    this.donacionService = donacionService;
    this.donanteService = donanteService;
    this.stringToLongConverter = stringToLongConverter;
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
      @RequestParam(defaultValue = "1") String page,
      @RequestParam(defaultValue = "10") String size,
      HttpSession session,
      Model model) {

    SesionUsuario sesion = (SesionUsuario) session.getAttribute(AuthController.ATRIBUTO_SESION);

    if (sesion == null) {
      SeguridadUtil.marcarAdvertenciaLogin(session, AuthController.MENSAJE_REQUIERE_LOGIN);
      return "redirect:/login";
    }
    if (!SeguridadUtil.esDonante(session)) {
      return "redirect:/forbidden";
    }

    Long pageParsed = stringToLongConverter.convert(page);
    int paginaSolicitada = (pageParsed == null || pageParsed < 1)
        ? DEFAULT_MIS_DONACIONES_PAGE
        : pageParsed.intValue();

    Long sizeParsed = stringToLongConverter.convert(size);
    int tamanoParsed = (sizeParsed == null || sizeParsed < 1)
        ? DEFAULT_MIS_DONACIONES_SIZE
        : sizeParsed.intValue();
    int tamanoValido = TAMANOS_PERMITIDOS_MIS_DONACIONES.contains(tamanoParsed)
        ? tamanoParsed
        : DEFAULT_MIS_DONACIONES_SIZE;

    model.addAttribute("usuarioNombre", sesion.username());

    model.addAttribute("estados", donacionesService.obtenerEstados());
    model.addAttribute("categorias", donacionesService.obtenerCategorias());

    if (categoriaId != null) {
      model.addAttribute("subcategorias", donacionesService.obtenerSubcategorias(categoriaId));
    }

    PaginaDonacionesFiltradasDto paginaDonaciones;
    try {
      paginaDonaciones = donacionesService.obtenerDonacionesFiltradasPaginadas(
          estadoId,
          categoriaId,
          subcategoriaIds,
          paginaSolicitada,
          tamanoValido,
          sesion);
    } catch (DemasiadasSolicitudesException e) {
      throw e;
    } catch (Exception e) {
      log.warn(
          "Error al obtener mis-donaciones para el donante {}: {}",
          sesion.id(),
          e.getMessage(),
          e);
      model.addAttribute(
          "errorServicio",
          "No pudimos cargar tus donaciones en este momento. Probá nuevamente en unos instantes.");
      paginaDonaciones = new PaginaDonacionesFiltradasDto(
          List.of(),
          DEFAULT_MIS_DONACIONES_PAGE,
          1,
          0L,
          tamanoValido);
    }

    String filtrosQuery =
        construirQueryFiltrosMisDonaciones(estadoId, categoriaId, subcategoriaIds);
    String urlTemplate = "/mis-donaciones?size=" + paginaDonaciones.size()
        + filtrosQuery + "&page=__PAGE__";
    String urlSize10 = "/mis-donaciones?size=10" + filtrosQuery
        + "&page=" + paginaDonaciones.currentPage();
    String urlSize20 = "/mis-donaciones?size=20" + filtrosQuery
        + "&page=" + paginaDonaciones.currentPage();
    String urlSize50 = "/mis-donaciones?size=50" + filtrosQuery
        + "&page=" + paginaDonaciones.currentPage();

    model.addAttribute("donaciones", paginaDonaciones.donaciones());
    model.addAttribute("donacionesJson", jsonDeVista.de(paginaDonaciones.donaciones()));
    model.addAttribute("currentPage", paginaDonaciones.currentPage());
    model.addAttribute("totalPages", paginaDonaciones.totalPages());
    model.addAttribute("totalElements", paginaDonaciones.totalElements());
    model.addAttribute("size", paginaDonaciones.size());
    model.addAttribute("urlTemplate", urlTemplate);
    model.addAttribute("urlSize10", urlSize10);
    model.addAttribute("urlSize20", urlSize20);
    model.addAttribute("urlSize50", urlSize50);

    model.addAttribute("titulo", "Mis Donaciones");
    model.addAttribute("conLeaflet", true);
    model.addAttribute("contenido", "donaciones/mis-donaciones");

    return "layout/base";
  }

  private String construirQueryFiltrosMisDonaciones(
      Long estadoId,
      Long categoriaId,
      List<Long> subcategoriaIds) {
    StringBuilder sb = new StringBuilder();
    if (estadoId != null) {
      sb.append("&estadoId=").append(estadoId);
    }
    if (categoriaId != null) {
      sb.append("&categoriaId=").append(categoriaId);
    }
    if (subcategoriaIds != null && !subcategoriaIds.isEmpty()) {
      for (Long subcatId : subcategoriaIds) {
        if (subcatId != null) {
          sb.append("&subcategoriaIds=").append(subcatId);
        }
      }
    }
    return sb.toString();
  }

  @GetMapping("/donaciones/nuevo/{donanteId}")
  public String obtenerFormularioCreacionDonacion(
      HttpSession session,
      @PathVariable Long donanteId,
      Model model,
      RedirectAttributes redirectAttributes) {
    if (!SeguridadUtil.esAdmin(session)) {
      return "redirect:/forbidden";
    }

    DonanteDto donante = donanteService.obtenerDonantePorId(donanteId);
    if (donante == null) {
      redirectAttributes.addFlashAttribute(
          "mensajeError",
          "No se encontró el donante seleccionado (ID " + donanteId + ").");
      return "redirect:/donantes";
    }

    DonacionForm form = new DonacionForm();
    form.setDonanteId(donanteId);
    form.getBienes().add(new BienForm());

    model.addAttribute("titulo", "Nueva Donación");
    model.addAttribute("donacion", form);
    model.addAttribute("todasSubcategorias", donacionesService.obtenerTodasSubcategorias());
    model.addAttribute("donante", donante);

    return "donaciones/donacion";
  }

  @PostMapping("/donaciones")
  public String crearDonacion(
      HttpSession session,
      @Valid @ModelAttribute("donacion") DonacionForm donacionForm,
      BindingResult bindingResult,
      Model model,
      RedirectAttributes redirectAttributes) {
    if (!SeguridadUtil.esAdmin(session)) {
      return "redirect:/forbidden";
    }

    List<SubcategoriaDto> todasSubcategorias = donacionesService.obtenerTodasSubcategorias();
    Set<String> subcategoriasValidas = todasSubcategorias != null
        ? todasSubcategorias.stream()
            .map(SubcategoriaDto::nombre)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet())
        : Set.of();

    long totalBytesFotos = 0L;
    if (donacionForm.getBienes() != null) {
      for (int i = 0; i < donacionForm.getBienes().size(); i++) {
        BienForm bien = donacionForm.getBienes().get(i);
        if (bien != null) {
          if (bien.getFechaVencimiento() != null
              && bien.getFechaVencimiento().isBefore(LocalDate.now())) {
            bindingResult.rejectValue(
                "bienes[" + i + "].fechaVencimiento",
                "error.fechaVencimiento",
                "La fecha de vencimiento no puede ser anterior a la fecha actual.");
          } else if (bien.isPerecedero() && bien.getFechaVencimiento() == null) {
            bindingResult.rejectValue(
                "bienes[" + i + "].fechaVencimiento",
                "error.fechaVencimiento",
                "Un bien perecedero debe tener fecha de vencimiento.");
          }

          totalBytesFotos += procesarFotoBien(bien, i, bindingResult);

          if (bien.getSubcategoria() == null || bien.getSubcategoria().isBlank()) {
            bindingResult.rejectValue(
                "bienes[" + i + "].subcategoria",
                "error.subcategoria",
                "La subcategoría es obligatoria");
          } else {
            String subcatNombre = bien.getSubcategoria().trim();
            String subcatNormalizada = Normalizer.normalize(subcatNombre, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
            Optional<String> coincidencia = subcategoriasValidas.stream()
                .filter(s -> {
                  if (s.equalsIgnoreCase(subcatNombre)) {
                    return true;
                  }
                  String sNorm = Normalizer.normalize(s, Normalizer.Form.NFD)
                      .replaceAll("\\p{M}", "");
                  return sNorm.equalsIgnoreCase(subcatNormalizada);
                })
                .findFirst();

            if (coincidencia.isPresent()) {
              bien.setSubcategoria(coincidencia.get());
            } else {
              bindingResult.rejectValue(
                  "bienes[" + i + "].subcategoria",
                  "error.subcategoria",
                  "La subcategoría '" + subcatNombre
                      + "' no es válida. Por favor, selecciona una de la lista.");
            }
          }
        }
      }
    }

    if (totalBytesFotos > ValidadorImagenUtil.MAX_TOTAL_FOTOS_BYTES) {
      model.addAttribute(
          "error",
          "El peso total de las fotografías adjuntas supera el límite permitido de 25 MB "
              + "por donación. Reducí el tamaño o la cantidad de imágenes.");
      prepararModeloFormulario(model, donacionForm, todasSubcategorias);
      return "donaciones/donacion";
    }

    if (bindingResult.hasErrors()) {
      prepararModeloFormulario(model, donacionForm, todasSubcategorias);
      return "donaciones/donacion";
    }

    try {
      int cantidadSegmentadas = donacionService.crearDonacion(donacionForm);
      String mensajeExito = cantidadSegmentadas > 1
          ? "Donación recibida correctamente en depósito. Se segmentó automáticamente en "
              + cantidadSegmentadas
              + " donaciones independientes (estado: En depósito)."
          : "Donación recibida correctamente en depósito (estado: En depósito).";
      redirectAttributes.addFlashAttribute("mensajeExito", mensajeExito);
      return "redirect:/disponibles";
    } catch (HttpClientErrorException.BadRequest e) {
      String body = e.getResponseBodyAsString();
      String mensaje = body.contains("subcategory")
          ? "Una de las subcategorías seleccionadas no es válida en el sistema."
          : ExtractorMensajeError.extraer(
              e, "No se pudo registrar la donación. Revisá los datos ingresados.");
      model.addAttribute("error", mensaje);
      prepararModeloFormulario(model, donacionForm, todasSubcategorias);
      return "donaciones/donacion";
    } catch (HttpClientErrorException e) {
      if (e.getStatusCode().value() == HttpStatus.PAYLOAD_TOO_LARGE.value()) {
        log.warn("Carga de donación excede límite de tamaño en backend: {}", e.getMessage());
        model.addAttribute(
            "error",
            "El tamaño total de las fotografías supera el límite permitido por el servidor. "
                + "Probá adjuntar imágenes más livianas o en menor cantidad.");
      } else {
        model.addAttribute(
            "error",
            ExtractorMensajeError.extraer(
                e, "No se pudo registrar la donación. Revisá los datos ingresados."));
      }
      prepararModeloFormulario(model, donacionForm, todasSubcategorias);
      return "donaciones/donacion";
    } catch (HttpServerErrorException.ServiceUnavailable
        | HttpServerErrorException.GatewayTimeout
        | BackendNoDisponibleException
        | ResourceAccessException e) {
      log.warn("Servicio de donaciones demorado o no disponible al registrar: {}", e.getMessage());
      model.addAttribute(
          "error",
          "El servicio de donaciones está demorando demasiado o temporalmente no disponible. "
              + "Intentá nuevamente en unos instantes o reducí el peso de las fotografías.");
      prepararModeloFormulario(model, donacionForm, todasSubcategorias);
      return "donaciones/donacion";
    } catch (DemasiadasSolicitudesException e) {
      throw e;
    } catch (Exception e) {
      log.warn("Error inesperado al registrar donación: {}", e.getMessage());
      model.addAttribute("error", "Ocurrió un error inesperado al registrar la donación.");
      prepararModeloFormulario(model, donacionForm, todasSubcategorias);
      return "donaciones/donacion";
    }
  }

  private void prepararModeloFormulario(
      Model model,
      DonacionForm donacionForm,
      List<SubcategoriaDto> todasSubcategorias) {
    if (donacionForm.getBienes() == null || donacionForm.getBienes().isEmpty()) {
      donacionForm.setBienes(new ArrayList<>(List.of(new BienForm())));
    }
    model.addAttribute("titulo", "Nueva Donación");
    model.addAttribute("todasSubcategorias", todasSubcategorias);
    cargarDonanteSiExiste(model, donacionForm.getDonanteId());
  }

  private long procesarFotoBien(BienForm bien, int index, BindingResult bindingResult) {
    MultipartFile fotoArchivo = bien.getFotoArchivo();
    if (fotoArchivo == null || fotoArchivo.isEmpty()) {
      if (bien.getFoto() != null && bien.getFoto().isBlank()) {
        bien.setFoto(null);
      }
      if (bien.getFoto() != null && bien.getFoto().startsWith("data:")) {
        return (bien.getFoto().length() * 3L) / 4L;
      }
      return 0L;
    }

    String mimeFinal = ValidadorImagenUtil.normalizarMimePermitido(fotoArchivo.getContentType());
    if (mimeFinal == null) {
      bindingResult.rejectValue(
          "bienes[" + index + "].fotoArchivo",
          "error.fotoArchivo",
          "La fotografía debe ser una imagen válida (JPG, PNG, WEBP o GIF).");
      return 0L;
    }

    if (fotoArchivo.getSize() > ValidadorImagenUtil.MAX_FOTO_BYTES) {
      bindingResult.rejectValue(
          "bienes[" + index + "].fotoArchivo",
          "error.fotoArchivo",
          "La fotografía no puede superar los 5 MB.");
      return 0L;
    }

    try {
      byte[] bytes = fotoArchivo.getBytes();
      String tipoDetectado = ValidadorImagenUtil.detectarTipoPorFirma(bytes);
      if (tipoDetectado == null) {
        bindingResult.rejectValue(
            "bienes[" + index + "].fotoArchivo",
            "error.fotoArchivo",
            "La fotografía debe ser una imagen válida (JPG, PNG, WEBP o GIF).");
        return 0L;
      }
      String base64 = Base64.getEncoder().encodeToString(bytes);
      bien.setFoto("data:" + tipoDetectado + ";base64," + base64);
      return bytes.length;
    } catch (IOException ex) {
      log.warn("Error leyendo fotografía adjunta en bien {}: {}", index, ex.getMessage());
      bindingResult.rejectValue(
          "bienes[" + index + "].fotoArchivo",
          "error.fotoArchivo",
          "No se pudo procesar la fotografía seleccionada.");
      return 0L;
    }
  }

  private void cargarDonanteSiExiste(Model model, Long donanteId) {
    if (donanteId != null) {
      try {
        model.addAttribute("donante", donanteService.obtenerDonantePorId(donanteId));
      } catch (RestClientException e) {
        log.warn(
            "No se pudo obtener la información del donante con id {}: {}",
            donanteId,
            e.getMessage());
      }
    }
  }

  @GetMapping("/asignaciones/{donacionSegmentadaId}")
  public String obtenerVistaRankingAlgoritmos(
      HttpSession session,
      @PathVariable Long donacionSegmentadaId,
      Model model,
      RedirectAttributes redirectAttributes) {
    if (!SeguridadUtil.esAdmin(session)) {
      return "redirect:/forbidden";
    }

    List<RankingNecesidadesDto> rankings =
        donacionService.obtenerRankingAlgoritmos(donacionSegmentadaId);

    RankingNecesidadesDto rankingConsenso = rankings.stream()
        .filter(r -> "COINCIDENCIAS".equalsIgnoreCase(r.tipoAlgoritmo()))
        .findFirst()
        .orElse(null);

    List<RankingNecesidadesDto> rankingsAlgoritmos = rankings.stream()
        .filter(r -> !"COINCIDENCIAS".equalsIgnoreCase(r.tipoAlgoritmo()))
        .toList();

    DonacionSegmentadaDto donacion = rankings.stream()
        .map(RankingNecesidadesDto::donacion)
        .filter(Objects::nonNull)
        .findFirst()
        .orElseGet(() -> donacionService
            .obtenerDonacionSegmentadaPorId(donacionSegmentadaId)
            .orElse(null));

    if (donacion == null) {
      redirectAttributes.addFlashAttribute(
          "mensajeError",
          "No se encontró la donación #" + donacionSegmentadaId + ".");
      return "redirect:/disponibles";
    }

    model.addAttribute("titulo", "Ranking de Algoritmos");
    model.addAttribute("donacionSegmentadaId", donacionSegmentadaId);
    model.addAttribute("donacion", donacion);
    model.addAttribute("permiteMatchmaking", donacion.esEnDeposito());
    model.addAttribute("rankings", rankings);
    model.addAttribute("rankingConsenso", rankingConsenso);
    model.addAttribute("rankingsAlgoritmos", rankingsAlgoritmos);

    return "donaciones/fragments/ranking-algoritmos";
  }

  @GetMapping({"/disponibles", "/disponible"})
  public String obtenerVistaDonacionesDisponibles(
      HttpSession session,
      @RequestParam(defaultValue = "1", name = "page") String page,
      Model model) {
    if (!SeguridadUtil.esAdmin(session)) {
      return "redirect:/forbidden";
    }

    Long pageParsed = stringToLongConverter.convert(page);
    long paginaValida = (pageParsed == null || pageParsed < 1) ? 1L : pageParsed;
    List<DonacionSegmentadaDto> donaciones = List.of();
    int totalPages = 1;
    try {
      Page<DonacionSegmentadaDto> donacionesPage =
          donacionService.obtenerDonacionesEnDeposito(paginaValida);
      donaciones = donacionesPage != null ? donacionesPage.getContent() : List.of();
      totalPages = (donacionesPage != null && donacionesPage.getTotalPages() > 0)
          ? donacionesPage.getTotalPages()
          : 1;
    } catch (BackendNoDisponibleException | RestClientException ex) {
      log.warn("Error consultando donaciones en depósito: {}", ex.getMessage());
      model.addAttribute(
          "errorServicio",
          "No pudimos cargar las donaciones en depósito en este momento. "
              + "Probá nuevamente en unos instantes.");
    }

    List<DonacionSegmentadaDto> donacionesFallidas = List.of();
    try {
      List<DonacionSegmentadaDto> fallidas = donacionService.obtenerDonacionesEntregaFallida();
      donacionesFallidas = fallidas != null ? fallidas : List.of();
    } catch (BackendNoDisponibleException | RestClientException ex) {
      log.warn("Error consultando entregas fallidas pendientes de depósito: {}", ex.getMessage());
    }

    model.addAttribute("titulo", "Donaciones Disponibles en Depósito");
    model.addAttribute("donaciones", donaciones);
    model.addAttribute("donacionesFallidas", donacionesFallidas);
    model.addAttribute("totalPages", totalPages);
    model.addAttribute("currentPage", paginaValida);

    return "donaciones/disponibles";
  }

  @PostMapping("/donaciones/{id}/vencer")
  public String marcarDonacionVencida(
      HttpSession session,
      @PathVariable Long id,
      RedirectAttributes redirectAttributes) {
    if (!SeguridadUtil.esAdmin(session)) {
      return "redirect:/forbidden";
    }

    try {
      donacionService.cambiarEstado(id, ComandoTransicion.VENCER);
      redirectAttributes.addFlashAttribute(
          "mensajeExito", "La donación #" + id + " fue marcada como vencida.");
    } catch (RestClientResponseException ex) {
      redirectAttributes.addFlashAttribute(
          "mensajeError",
          ExtractorMensajeError.extraer(
              ex, "No pudimos marcar la donación #" + id + " como vencida."));
    } catch (BackendNoDisponibleException | RestClientException ex) {
      redirectAttributes.addFlashAttribute(
          "mensajeError",
          "No pudimos comunicarnos con el servicio de donaciones en este momento.");
    }
    return "redirect:/disponibles";
  }

  @GetMapping("/asignaciones")
  public String verAsignaciones(HttpSession session) {
    if (!SeguridadUtil.esAdmin(session)) {
      return "redirect:/forbidden";
    }
    return "redirect:/disponibles";
  }

  @PostMapping("/asignaciones")
  public String asignarDonacion(
      HttpSession session,
      @ModelAttribute AsignacionForm asignacionForm,
      RedirectAttributes redirectAttributes) {
    if (!SeguridadUtil.esAdmin(session)) {
      return "redirect:/forbidden";
    }

    if (asignacionForm == null || asignacionForm.getDonacionId() == null) {
      redirectAttributes.addFlashAttribute(
          "mensajeError",
          "Debés seleccionar una donación válida para realizar la asignación.");
      return "redirect:/disponibles";
    }

    Long donacionId = asignacionForm.getDonacionId();
    if (asignacionForm.getNecesidadMaterialId() == null) {
      redirectAttributes.addFlashAttribute(
          "mensajeError",
          "Debés seleccionar una necesidad material destino para confirmar la asignación.");
      return "redirect:/asignaciones/" + donacionId;
    }

    try {
      donacionService.asignarDonacion(asignacionForm);
      redirectAttributes.addFlashAttribute(
          "mensajeExito",
          "Donación #" + donacionId
              + " asignada correctamente (estado: Asignación realizada). "
              + "Se notificó a la entidad beneficiaria y a la persona donante.");
      return "redirect:/disponibles";
    } catch (RestClientResponseException ex) {
      redirectAttributes.addFlashAttribute(
          "mensajeError",
          "No se pudo confirmar la asignación: " + extraerMensajeError(ex));
      return "redirect:/asignaciones/" + donacionId;
    } catch (RestClientException ex) {
      redirectAttributes.addFlashAttribute(
          "mensajeError",
          "No se pudo comunicar con el servicio de donaciones para confirmar la asignación.");
      return "redirect:/asignaciones/" + donacionId;
    }
  }

  @PostMapping("/asignaciones/ejecucion")
  public String ejecutarAsignacion(
      HttpSession session,
      @RequestParam(required = false) Long donacionId,
      RedirectAttributes redirectAttributes) {
    if (!SeguridadUtil.esAdmin(session)) {
      return "redirect:/forbidden";
    }

    try {
      donacionService.ejecutarAsignacion();
      redirectAttributes.addFlashAttribute(
          "mensajeExito",
          "La solicitud de asignación de necesidades fue aceptada "
              + "y se está procesando en segundo plano.");
    } catch (HttpClientErrorException.Conflict ex) {
      redirectAttributes.addFlashAttribute(
          "mensajeError",
          ExtractorMensajeError.extraer(
              ex,
              "Ya se encuentra una instancia de asignación de necesidades en ejecución."));
    } catch (RestClientResponseException ex) {
      redirectAttributes.addFlashAttribute(
          "mensajeError",
          "Error al solicitar la asignación: " + extraerMensajeError(ex));
    } catch (DemasiadasSolicitudesException e) {
      throw e;
    } catch (Exception e) {
      log.warn("Error al solicitar el algoritmo de asignación: {}", e.getMessage());
      redirectAttributes.addFlashAttribute(
          "mensajeError",
          "No se pudo solicitar la asignación automática en este momento. Probá nuevamente.");
    }

    if (donacionId != null) {
      return "redirect:/asignaciones/" + donacionId;
    }
    return "redirect:/disponibles";
  }

  private String extraerMensajeError(RestClientResponseException ex) {
    return ExtractorMensajeError.extraer(ex, "Ocurrió un error al procesar la solicitud.");
  }
}

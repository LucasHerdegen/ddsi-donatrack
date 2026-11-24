package com.donatrack.frontend.controllers;

import static com.donatrack.frontend.controllers.AuthController.ATRIBUTO_SESION;

import com.donatrack.frontend.config.ExtractorMensajeError;
import com.donatrack.frontend.dto.api.donaciones.EntidadBeneficiariaDto;
import com.donatrack.frontend.dto.api.donaciones.NecesidadMaterialRequestDto;
import com.donatrack.frontend.dto.vistas.CategoriaDto;
import com.donatrack.frontend.dto.vistas.CoordenadasDto;
import com.donatrack.frontend.dto.vistas.DonacionesAsignadasDto;
import com.donatrack.frontend.dto.vistas.NecesidadDto;
import com.donatrack.frontend.dto.vistas.NotificacionDto;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.dto.vistas.SubcategoriDto;
import com.donatrack.frontend.dto.vistas.SubcategoriaDto;
import com.donatrack.frontend.exceptions.BackendNoDisponibleException;
import com.donatrack.frontend.exceptions.DemasiadasSolicitudesException;
import com.donatrack.frontend.forms.AumentarCantidadForm;
import com.donatrack.frontend.forms.NecesidadForm;
import com.donatrack.frontend.services.DonacionesService;
import com.donatrack.frontend.services.EntidadBeneficiariaIdResolver;
import com.donatrack.frontend.services.EntidadesBeneficiariasService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class EntidadesBeneficiariasController {

  private static final Logger log = LoggerFactory.getLogger(EntidadesBeneficiariasController.class);
  private static final Set<String> PERIODICIDADES_VALIDAS =
      Set.of("SEMANAL", "QUINCENAL", "MENSUAL");
  private static final String FLASH_DONACION_CONFIRMADA_ID = "donacionRecienConfirmadaId";
  private static final String FLASH_DONACION_FALLIDA_ID = "donacionRecienFallidaId";
  private static final int MAX_LONGITUD_RECLAMO = 1000;

  private final EntidadesBeneficiariasService entidadesService;
  private final EntidadBeneficiariaIdResolver entidadIdResolver;
  private final DonacionesService donacionesService;

  public EntidadesBeneficiariasController(
      EntidadesBeneficiariasService entidadesService,
      EntidadBeneficiariaIdResolver entidadIdResolver) {
    this(entidadesService, entidadIdResolver, null);
  }

  @Autowired
  public EntidadesBeneficiariasController(
      EntidadesBeneficiariasService entidadesService,
      EntidadBeneficiariaIdResolver entidadIdResolver,
      DonacionesService donacionesService) {
    this.entidadesService = entidadesService;
    this.entidadIdResolver = entidadIdResolver;
    this.donacionesService = donacionesService;
  }

  private void cargarNotificaciones(Model model, Long idUsuario) {
    List<NotificacionDto> notificaciones = entidadesService.obtenerNotificaciones(idUsuario);
    List<NotificacionDto> noLeidas = notificaciones.stream()
        .filter(n -> !n.leida())
        .toList();

    model.addAttribute("notificacionesNoLeidas", noLeidas);
    model.addAttribute("hayNotificacionesNoLeidas", !noLeidas.isEmpty());
    model.addAttribute("sinLeerCount", noLeidas.size());
  }

  private void cargarEntidad(Model model, Long idEntidad) {
    EntidadBeneficiariaDto entidad = entidadesService.obtenerEntidad(idEntidad);
    if (entidad != null && entidad.razonSocial() != null) {
      model.addAttribute("razonSocial", entidad.razonSocial());
    }
  }

  private List<SubcategoriaDto> obtenerSubcategoriasDisponibles() {
    List<SubcategoriaDto> desdeEntidad = entidadesService.obtenerSubcategorias();
    if (desdeEntidad != null && !desdeEntidad.isEmpty()) {
      return desdeEntidad;
    }
    if (donacionesService != null) {
      List<SubcategoriaDto> todas = donacionesService.obtenerTodasSubcategorias();
      if (todas != null && !todas.isEmpty()) {
        return todas;
      }
    }
    return List.of();
  }

  private List<CategoriaDto> obtenerCategoriasDisponibles(List<SubcategoriaDto> subcategorias) {
    if (donacionesService != null) {
      List<CategoriaDto> categorias = donacionesService.obtenerCategorias();
      if (categorias != null && !categorias.isEmpty()) {
        return categorias;
      }
    }
    return subcategorias.stream()
        .map(SubcategoriaDto::categoria)
        .filter(Objects::nonNull)
        .filter(c -> c.nombre() != null && !c.nombre().isBlank())
        .distinct()
        .sorted(Comparator.comparing(CategoriaDto::nombre))
        .toList();
  }

  private void cargarCategoriasYSubcategorias(
      Model model,
      List<SubcategoriaDto> subcategorias) {
    model.addAttribute("subcategorias", subcategorias);
    model.addAttribute("todasSubcategorias", subcategorias);
    model.addAttribute("categorias", obtenerCategoriasDisponibles(subcategorias));
  }

  private Long idUsuarioDe(HttpSession session) {
    SesionUsuario sesion = session == null
        ? null
        : (SesionUsuario) session.getAttribute(ATRIBUTO_SESION);
    if (sesion == null || sesion.id() == null) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
    }
    return sesion.id();
  }

  private Long idEntidadDe(HttpSession session) {
    return entidadIdResolver.resolver(idUsuarioDe(session));
  }

  private SubcategoriaDto resolverSubcategoriaFormulario(
      NecesidadForm form,
      BindingResult result,
      List<SubcategoriaDto> subcategorias) {
    if (form.getSubcategoriaId() != null) {
      SubcategoriaDto porId = subcategorias.stream()
          .filter(s -> Objects.equals(s.id(), form.getSubcategoriaId()))
          .findFirst()
          .orElse(null);
      if (porId == null) {
        result.rejectValue(
            "subcategoriaId",
            "error.subcategoriaId",
            "Seleccioná una subcategoría válida de la lista");
        return null;
      }
      if (tieneCategoriaInconsistentente(form, porId)) {
        result.rejectValue(
            "subcategoria",
            "subcategoria.invalida",
            "La subcategoría seleccionada no pertenece a la categoría elegida");
        return null;
      }
      return porId;
    }

    if (form.getSubcategoria() != null && !form.getSubcategoria().isBlank()) {
      if (form.getCategoria() == null || form.getCategoria().isBlank()) {
        result.rejectValue("categoria", "categoria.requerida", "Seleccioná una categoría");
        return null;
      }
      String buscado = form.getSubcategoria().trim().toLowerCase(Locale.ROOT);
      SubcategoriaDto porNombre = subcategorias.stream()
          .filter(s -> s.nombre() != null
              && s.nombre().trim().toLowerCase(Locale.ROOT).equals(buscado))
          .findFirst()
          .orElse(null);
      if (porNombre == null) {
        result.rejectValue(
            "subcategoria",
            "subcategoria.invalida",
            "Seleccioná una subcategoría válida de la lista");
        return null;
      }
      if (tieneCategoriaInconsistentente(form, porNombre)) {
        result.rejectValue(
            "subcategoria",
            "subcategoria.invalida",
            "La subcategoría seleccionada no pertenece a la categoría elegida");
        return null;
      }
      return porNombre;
    }

    result.rejectValue(
        "subcategoriaId",
        "error.subcategoriaId",
        "Seleccioná una subcategoría válida de la lista");
    return null;
  }

  private boolean tieneCategoriaInconsistentente(
      NecesidadForm form,
      SubcategoriaDto subcategoria) {
    if (form.getCategoria() == null || form.getCategoria().isBlank()) {
      return false;
    }
    String categoriaSub = subcategoria.categoriaNombre();
    return categoriaSub != null
        && !categoriaSub.trim().equalsIgnoreCase(form.getCategoria().trim());
  }

  @GetMapping("/entidad/donacionesAsignadas/{id}/confirmar-recepcion/reclamo")
  public String realizarReclamo(
      Model model,
      @PathVariable Long id,
      HttpSession session,
      RedirectAttributes redirectAttributes) {
    Long idEntidad = idEntidadDe(session);
    Long idUsuario = idUsuarioDe(session);
    DonacionesAsignadasDto donacion = buscarDonacionEnTraslado(
        id,
        idEntidad,
        redirectAttributes,
        "Solo podés informar un inconveniente cuando la donación está en traslado.");
    if (donacion == null) {
      return "redirect:/entidad/donacionesAsignadas";
    }
    model.addAttribute("id", id);
    model.addAttribute("idEntidad", idEntidad);
    model.addAttribute("titulo", "Estado de donaciones");
    model.addAttribute("vista", "formulario-reclamo");
    model.addAttribute("donacion", donacion);
    cargarNotificaciones(model, idUsuario);
    cargarEntidad(model, idEntidad);
    return "entidadBeneficiaria/entidadBeneficiaria";
  }

  @PostMapping("/entidad/donacionesAsignadas/{id}/confirmar-recepcion/reclamo")
  public String enviarReclamo(
      @PathVariable Long id,
      @RequestParam(value = "mensaje", required = false) String mensaje,
      RedirectAttributes redirectAttributes) {
    if (mensaje == null || mensaje.isBlank() || mensaje.trim().length() > MAX_LONGITUD_RECLAMO) {
      redirectAttributes.addFlashAttribute(
          "mensajeError",
          "Describí el motivo del inconveniente (entre 1 y "
              + MAX_LONGITUD_RECLAMO
              + " caracteres).");
      return "redirect:/entidad/donacionesAsignadas/" + id + "/confirmar-recepcion/reclamo";
    }

    try {
      entidadesService.reportarInconveniente(id, mensaje.trim());
      redirectAttributes.addFlashAttribute(
          "mensajeExito",
          "Se registró el inconveniente para la donación #" + id + ".");
      redirectAttributes.addFlashAttribute(FLASH_DONACION_FALLIDA_ID, id);
      return "redirect:/entidad/donacionesAsignadas";
    } catch (DemasiadasSolicitudesException ex) {
      throw ex;
    } catch (RestClientResponseException ex) {
      log.warn("Error HTTP al registrar inconveniente de donación {}: {}", id, ex.getMessage());
      redirectAttributes.addFlashAttribute("mensajeError", extraerMensajeError(ex));
      return "redirect:/entidad/donacionesAsignadas/" + id + "/confirmar-recepcion/reclamo";
    } catch (RuntimeException ex) {
      log.warn(
          "Error al registrar inconveniente de donación {}: {}", id, ex.getMessage(), ex);
      redirectAttributes.addFlashAttribute(
          "mensajeError",
          "No pudimos registrar el inconveniente en este momento. "
              + "Probá nuevamente en unos instantes.");
      return "redirect:/entidad/donacionesAsignadas/" + id + "/confirmar-recepcion/reclamo";
    }
  }

  @GetMapping("/entidad/donacionesAsignadas")
  public String verDonaciones(Model model, HttpSession session) {
    Long idEntidad = idEntidadDe(session);
    Long idUsuario = idUsuarioDe(session);
    Long confirmadaId = extraerIdFlash(model.getAttribute(FLASH_DONACION_CONFIRMADA_ID));
    Long fallidaId = extraerIdFlash(model.getAttribute(FLASH_DONACION_FALLIDA_ID));
    List<DonacionesAsignadasDto> donaciones = proyectarEstadoReciente(
        entidadesService.obtenerDonaciones(idEntidad), confirmadaId, fallidaId);
    model.addAttribute("idEntidad", idEntidad);
    model.addAttribute("titulo", "Estado de donaciones");
    model.addAttribute("vista", "donaciones");
    model.addAttribute("donaciones", donaciones);
    cargarNotificaciones(model, idUsuario);
    cargarEntidad(model, idEntidad);
    return "entidadBeneficiaria/entidadBeneficiaria";
  }

  @GetMapping("/entidad/donaciones/{id}/confirmar-recepcion")
  public String mostrarFormularioRecepcion(
      @PathVariable Long id,
      Model model,
      HttpSession session,
      RedirectAttributes redirectAttributes) {
    Long idEntidad = idEntidadDe(session);
    Long idUsuario = idUsuarioDe(session);

    DonacionesAsignadasDto donacion = buscarDonacionEnTraslado(
        id,
        idEntidad,
        redirectAttributes,
        "Solo podés confirmar la recepción de donaciones que están en traslado.");
    if (donacion == null) {
      return "redirect:/entidad/donacionesAsignadas";
    }
    model.addAttribute("vista", "imagenes");
    model.addAttribute("titulo", "Estado de donaciones");
    model.addAttribute("donacion", donacion);
    model.addAttribute("idEntidad", idEntidad);
    cargarNotificaciones(model, idUsuario);
    cargarEntidad(model, idEntidad);
    return "entidadBeneficiaria/entidadBeneficiaria";
  }

  @PostMapping("/entidad/donaciones/{id}/recepcion")
  public String confirmarRecepcion(
      @PathVariable Long id,
      @RequestParam(value = "fotos", required = false) MultipartFile[] fotos,
      RedirectAttributes redirectAttributes) {
    if (fotos == null || fotos.length == 0
        || Arrays.stream(fotos).allMatch(f -> f == null || f.isEmpty())) {
      redirectAttributes.addFlashAttribute(
          "mensajeError", "Debés adjuntar al menos una foto para confirmar la recepción.");
      return "redirect:/entidad/donaciones/" + id + "/confirmar-recepcion";
    }
    try {
      entidadesService.confirmacionDeDonacion(id, fotos);
      redirectAttributes.addFlashAttribute(
          "mensajeExito",
          "Recepción de la donación #" + id + " confirmada correctamente.");
      redirectAttributes.addFlashAttribute(FLASH_DONACION_CONFIRMADA_ID, id);
      return "redirect:/entidad/donacionesAsignadas";
    } catch (IllegalArgumentException ex) {
      redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
      return "redirect:/entidad/donaciones/" + id + "/confirmar-recepcion";
    } catch (DemasiadasSolicitudesException ex) {
      throw ex;
    } catch (RestClientResponseException ex) {
      log.warn("Error HTTP al confirmar recepción de donación {}: {}", id, ex.getMessage());
      redirectAttributes.addFlashAttribute("mensajeError", extraerMensajeError(ex));
      return "redirect:/entidad/donaciones/" + id + "/confirmar-recepcion";
    } catch (RuntimeException ex) {
      log.warn("Error al confirmar recepción de donación {}: {}", id, ex.getMessage(), ex);
      redirectAttributes.addFlashAttribute(
          "mensajeError",
          "No pudimos confirmar la recepción en este momento. Probá nuevamente en unos instantes.");
      return "redirect:/entidad/donaciones/" + id + "/confirmar-recepcion";
    }
  }

  private DonacionesAsignadasDto buscarDonacionEnTraslado(
      Long id,
      Long idEntidad,
      RedirectAttributes redirectAttributes,
      String mensajeEstadoInvalido) {
    DonacionesAsignadasDto donacion = entidadesService.obtenerDonaciones(idEntidad).stream()
        .filter(a -> a.id().equals(id))
        .findFirst()
        .orElse(null);
    if (donacion == null) {
      redirectAttributes.addFlashAttribute("mensajeError", "No se encontró la donación indicada.");
      return null;
    }
    if (!esEnTraslado(donacion)) {
      redirectAttributes.addFlashAttribute(
          "mensajeError",
          mensajeEstadoInvalido + " Estado actual: " + donacion.estadoLegible() + ".");
      return null;
    }
    return donacion;
  }

  private boolean esEnTraslado(DonacionesAsignadasDto donacion) {
    if (donacion == null || donacion.estado() == null) {
      return false;
    }
    String normalizado = donacion.estado().trim().toUpperCase(Locale.ROOT);
    return "EN_TRASLADO".equals(normalizado) || "EN TRASLADO".equals(normalizado);
  }

  private Long extraerIdFlash(Object valor) {
    return valor instanceof Number numero ? numero.longValue() : null;
  }

  private List<DonacionesAsignadasDto> proyectarEstadoReciente(
      List<DonacionesAsignadasDto> donaciones,
      Long confirmadaId,
      Long fallidaId) {
    if (donaciones == null || (confirmadaId == null && fallidaId == null)) {
      return donaciones;
    }
    return donaciones.stream()
        .map(d -> proyectarItem(d, confirmadaId, fallidaId))
        .toList();
  }

  private DonacionesAsignadasDto proyectarItem(
      DonacionesAsignadasDto donacion,
      Long confirmadaId,
      Long fallidaId) {
    if (donacion == null || !esEnTraslado(donacion)) {
      return donacion;
    }
    if (Objects.equals(donacion.id(), confirmadaId)) {
      return new DonacionesAsignadasDto(
          donacion.id(),
          donacion.descripcion(),
          "ENTREGADA",
          donacion.fechaIngreso(),
          donacion.cantidadItems());
    }
    if (Objects.equals(donacion.id(), fallidaId)) {
      return new DonacionesAsignadasDto(
          donacion.id(),
          donacion.descripcion(),
          "ENTREGA_FALLIDA",
          donacion.fechaIngreso(),
          donacion.cantidadItems());
    }
    return donacion;
  }

  @GetMapping("/entidad/necesidades")
  public String verNecesitdades(Model model, HttpSession session) {
    Long idEntidad = idEntidadDe(session);
    Long idUsuario = idUsuarioDe(session);
    List<NecesidadDto> necesidades;
    try {
      necesidades = entidadesService.obtenerNecesidades(idEntidad);
    } catch (DemasiadasSolicitudesException ex) {
      throw ex;
    } catch (RuntimeException ex) {
      log.warn("Error cargando necesidades para entidad {}: {}", idEntidad, ex.getMessage());
      necesidades = List.of();
      model.addAttribute(
          "errorServicio",
          "No pudimos cargar tus necesidades en este momento. Probá nuevamente en unos instantes.");
    }
    model.addAttribute("necesidades", necesidades);
    model.addAttribute("idEntidad", idEntidad);
    model.addAttribute("titulo", "Listado de Necesidades");
    model.addAttribute("vista", "lista");
    cargarNotificaciones(model, idUsuario);
    cargarEntidad(model, idEntidad);
    return "entidadBeneficiaria/entidadBeneficiaria";
  }

  @PostMapping("/entidad/necesidades/{id}/eliminar")
  public String eliminarNecesidad(@PathVariable Long id, HttpSession session) {
    Long idEntidad = idEntidadDe(session);
    entidadesService.eliminarNecesidad(id, idEntidad);
    return "redirect:/entidad/necesidades";
  }

  @GetMapping("/entidad/necesidades/{id}/editar")
  public String mostrarFormularioEdicion(
      @PathVariable Long id,
      Model model,
      HttpSession session) {
    Long idEntidad = idEntidadDe(session);
    Long idUsuario = idUsuarioDe(session);

    NecesidadDto necesidad = entidadesService.obtenerNecesidades(idEntidad).stream()
        .filter(a -> a.id().equals(id))
        .findFirst()
        .orElse(null);
    if (necesidad == null) {
      return "redirect:/entidad/necesidades";
    }

    List<SubcategoriaDto> subcategorias = obtenerSubcategoriasDisponibles();
    NecesidadForm form = new NecesidadForm();
    form.setNombre(necesidad.nombre());
    form.setDescripcion(necesidad.descripcion());
    form.setCantidadSolicitada(necesidad.cantidadSolicitada());
    form.setEsUrgente(necesidad.esUrgente());
    form.setEsRecurrente(necesidad.esRecurrente());
    form.setTipoNecesidad(necesidad.esRecurrente() ? "RECURRENTE" : "EXTRAORDINARIA");
    form.setMotivo(necesidad.motivo());
    form.setPeriodicidad(
        necesidad.periodicidad() != null ? necesidad.periodicidad() : "SEMANAL");
    form.setFechaLimite(necesidad.fechaLimite());

    if (necesidad.subCategoria() != null) {
      form.setSubcategoriaId(necesidad.subCategoria().id());
      form.setSubcategoria(necesidad.subCategoria().nombre());
      form.setNombreCat(necesidad.subCategoria().nombre());
      String categoriaNombre = necesidad.subCategoria().categoria() != null
          ? necesidad.subCategoria().categoria().nombre()
          : null;
      if (categoriaNombre == null && necesidad.subCategoria().nombre() != null) {
        String buscada = necesidad.subCategoria().nombre().trim().toLowerCase(Locale.ROOT);
        categoriaNombre = subcategorias.stream()
            .filter(s -> s.nombre() != null
                && s.nombre().trim().toLowerCase(Locale.ROOT).equals(buscada))
            .map(SubcategoriaDto::categoriaNombre)
            .filter(Objects::nonNull)
            .findFirst()
            .orElse(null);
      }
      form.setCategoria(categoriaNombre);
    }

    model.addAttribute("necesidad", form);
    cargarCategoriasYSubcategorias(model, subcategorias);
    model.addAttribute("idEntidad", idEntidad);
    model.addAttribute("idNecesidad", necesidad.id());
    model.addAttribute(
        "idCat",
        necesidad.subCategoria() != null ? necesidad.subCategoria().id() : null);
    model.addAttribute("titulo", "Mis necesidades");
    model.addAttribute("vista", "formulario");
    model.addAttribute("modo", "editar");
    cargarNotificaciones(model, idUsuario);
    cargarEntidad(model, idEntidad);
    return "entidadBeneficiaria/entidadBeneficiaria";
  }

  @PostMapping("/entidad/necesidades/{id}/editar")
  public String enviarNecesidadEdicion(
      @Valid @ModelAttribute("necesidad") NecesidadForm form,
      BindingResult result,
      @PathVariable Long id,
      @RequestParam(required = false) Long idCat,
      Model model,
      HttpSession session) {
    Long idEntidad = idEntidadDe(session);
    Long idUsuario = idUsuarioDe(session);
    List<SubcategoriaDto> subcategorias = obtenerSubcategoriasDisponibles();

    SubcategoriaDto subcategoriaSeleccionada =
        resolverSubcategoriaFormulario(form, result, subcategorias);

    if (result.hasErrors() || subcategoriaSeleccionada == null) {
      model.addAttribute("idNecesidad", id);
      model.addAttribute("idEntidad", idEntidad);
      model.addAttribute("idCat", idCat);
      cargarCategoriasYSubcategorias(model, subcategorias);
      model.addAttribute("titulo", "Mis necesidades");
      model.addAttribute("vista", "formulario");
      model.addAttribute("modo", "editar");
      cargarNotificaciones(model, idUsuario);
      cargarEntidad(model, idEntidad);
      return "entidadBeneficiaria/entidadBeneficiaria";
    }

    SubcategoriDto subCategoria = new SubcategoriDto(
        subcategoriaSeleccionada.id(),
        subcategoriaSeleccionada.nombre(),
        subcategoriaSeleccionada.categoria(),
        subcategoriaSeleccionada.unidadMedidaSegura());

    NecesidadDto necesidadDto = new NecesidadDto(
        id,
        form.getNombre(),
        form.getDescripcion(),
        0,
        form.getCantidadSolicitada(),
        form.isEsUrgente(),
        LocalDate.now(),
        subCategoria,
        form.esTipoRecurrente());

    entidadesService.editarNecesidad(necesidadDto, idEntidad);
    return "redirect:/entidad/necesidades";
  }

  @GetMapping("/entidad/necesidades/nueva")
  public String nuevaNecesidad(Model model, HttpSession session) {
    Long idEntidad = idEntidadDe(session);
    Long idUsuario = idUsuarioDe(session);
    List<SubcategoriaDto> subcategorias = obtenerSubcategoriasDisponibles();
    model.addAttribute("necesidad", new NecesidadForm());
    cargarCategoriasYSubcategorias(model, subcategorias);
    model.addAttribute("idEntidad", idEntidad);
    model.addAttribute("titulo", "Mis necesidades");
    model.addAttribute("vista", "formulario");
    model.addAttribute("modo", "crear");
    cargarNotificaciones(model, idUsuario);
    cargarEntidad(model, idEntidad);
    return "entidadBeneficiaria/entidadBeneficiaria";
  }

  @PostMapping("/entidad/necesidades/nueva")
  public String crearNecesidad(
      @Valid @ModelAttribute("necesidad") NecesidadForm form,
      BindingResult result,
      Model model,
      HttpSession session,
      RedirectAttributes redirectAttributes) {
    Long idEntidad = idEntidadDe(session);
    Long idUsuario = idUsuarioDe(session);
    List<SubcategoriaDto> subcategorias = obtenerSubcategoriasDisponibles();

    boolean esRecurrente = form.esTipoRecurrente();
    form.setEsRecurrente(esRecurrente);
    form.setTipoNecesidad(esRecurrente ? "RECURRENTE" : "EXTRAORDINARIA");

    if (esRecurrente) {
      String periodicidadNorm = form.getPeriodicidad() == null
          ? ""
          : form.getPeriodicidad().trim().toUpperCase(Locale.ROOT);
      if (!PERIODICIDADES_VALIDAS.contains(periodicidadNorm)) {
        result.rejectValue(
            "periodicidad",
            "error.periodicidad",
            "Seleccioná una periodicidad válida (Semanal, Quincenal o Mensual)");
      } else {
        form.setPeriodicidad(periodicidadNorm);
      }
    } else {
      if (form.getMotivo() == null || form.getMotivo().isBlank()) {
        result.rejectValue(
            "motivo",
            "error.motivo",
            "Indicá el motivo puntual o emergencia de esta necesidad extraordinaria");
      }
      if (form.getFechaLimite() != null && form.getFechaLimite().isBefore(LocalDate.now())) {
        result.rejectValue(
            "fechaLimite",
            "error.fechaLimite",
            "La fecha límite no puede ser anterior a hoy");
      }
    }

    SubcategoriaDto subcategoriaElegida =
        resolverSubcategoriaFormulario(form, result, subcategorias);

    if (result.hasErrors() || subcategoriaElegida == null) {
      prepararVistaFormularioCrear(model, idEntidad, idUsuario, subcategorias);
      return "entidadBeneficiaria/entidadBeneficiaria";
    }

    NecesidadMaterialRequestDto.SubcategoriaRefDto subcategoriaRef =
        new NecesidadMaterialRequestDto.SubcategoriaRefDto(
            subcategoriaElegida.id(),
            subcategoriaElegida.nombre());

    NecesidadMaterialRequestDto requestDto = NecesidadMaterialRequestDto.builder()
        .nombre(form.getNombre().trim())
        .descripcion(form.getDescripcion().trim())
        .subcategoria(subcategoriaRef)
        .cantidadSolicitada(form.getCantidadSolicitada())
        .esUrgente(!esRecurrente && form.isEsUrgente())
        .esRecurrente(esRecurrente)
        .fecha(LocalDate.now())
        .motivo(esRecurrente ? null : form.getMotivo().trim())
        .periodicidad(esRecurrente ? form.getPeriodicidad() : null)
        .fechaLimite(esRecurrente ? null : form.getFechaLimite())
        .build();

    try {
      entidadesService.crearNecesidad(requestDto, idEntidad);
      redirectAttributes.addFlashAttribute(
          "mensajeExito",
          "Necesidad material registrada correctamente con 0% de cobertura inicial.");
      return "redirect:/entidad/necesidades";
    } catch (RestClientResponseException ex) {
      model.addAttribute("mensajeError", extraerMensajeError(ex));
      prepararVistaFormularioCrear(model, idEntidad, idUsuario, subcategorias);
      return "entidadBeneficiaria/entidadBeneficiaria";
    } catch (RestClientException ex) {
      model.addAttribute(
          "mensajeError",
          "No se pudo conectar con el servicio de donaciones. Intentá nuevamente.");
      prepararVistaFormularioCrear(model, idEntidad, idUsuario, subcategorias);
      return "entidadBeneficiaria/entidadBeneficiaria";
    }
  }

  private void prepararVistaFormularioCrear(
      Model model,
      Long idEntidad,
      Long idUsuario,
      List<SubcategoriaDto> subcategorias) {
    model.addAttribute("idEntidad", idEntidad);
    cargarCategoriasYSubcategorias(model, subcategorias);
    model.addAttribute("titulo", "Mis necesidades");
    model.addAttribute("vista", "formulario");
    model.addAttribute("modo", "crear");
    cargarNotificaciones(model, idUsuario);
    cargarEntidad(model, idEntidad);
  }

  @GetMapping("/entidad/necesidades/{id}/aumentar-cantidad")
  public String mostrarFormularioAumentarCantidad(
      @PathVariable Long id,
      Model model,
      HttpSession session) {
    Long idEntidad = idEntidadDe(session);
    Long idUsuario = idUsuarioDe(session);

    NecesidadDto necesidad = entidadesService.obtenerNecesidades(idEntidad).stream()
        .filter(a -> a.id().equals(id))
        .findFirst()
        .orElse(null);

    if (necesidad == null) {
      return "redirect:/entidad/necesidades";
    }

    AumentarCantidadForm form = new AumentarCantidadForm();
    form.setCantidadSolicitada(necesidad.cantidadSolicitada() + 1);

    model.addAttribute("aumento", form);
    model.addAttribute("necesidadDetalle", necesidad);
    model.addAttribute("cantidadActual", necesidad.cantidadSolicitada());
    model.addAttribute("idEntidad", idEntidad);
    model.addAttribute("idNecesidad", necesidad.id());
    model.addAttribute("titulo", "Mis necesidades");
    model.addAttribute("vista", "formulario");
    model.addAttribute("modo", "aumentar-cantidad");
    cargarNotificaciones(model, idUsuario);
    cargarEntidad(model, idEntidad);
    return "entidadBeneficiaria/entidadBeneficiaria";
  }

  @PostMapping("/entidad/necesidades/{id}/aumentar-cantidad")
  public String enviarAumentarCantidad(
      @Valid @ModelAttribute("aumento") AumentarCantidadForm form,
      BindingResult result,
      @PathVariable Long id,
      Model model,
      HttpSession session,
      RedirectAttributes redirectAttributes) {
    Long idEntidad = idEntidadDe(session);
    Long idUsuario = idUsuarioDe(session);

    NecesidadDto necesidadDetalle = entidadesService.obtenerNecesidades(idEntidad).stream()
        .filter(a -> a.id().equals(id))
        .findFirst()
        .orElse(null);

    if (necesidadDetalle == null) {
      return "redirect:/entidad/necesidades";
    }

    if (form.getCantidadSolicitada() != null
        && form.getCantidadSolicitada() <= necesidadDetalle.cantidadSolicitada()) {
      result.rejectValue(
          "cantidadSolicitada",
          "error.cantidadSolicitada",
          "La nueva cantidad debe ser mayor a la actual ("
              + necesidadDetalle.cantidadSolicitada() + ")");
    }

    if (result.hasErrors()) {
      prepararVistaAumentarCantidad(model, id, idEntidad, idUsuario, necesidadDetalle);
      return "entidadBeneficiaria/entidadBeneficiaria";
    }

    try {
      entidadesService.aumentarCantidadNecesidad(id, idEntidad, form.getCantidadSolicitada());
      redirectAttributes.addFlashAttribute(
          "mensajeExito",
          "Cantidad solicitada actualizada correctamente.");
      return "redirect:/entidad/necesidades";
    } catch (RestClientResponseException ex) {
      model.addAttribute("mensajeError", extraerMensajeError(ex));
      prepararVistaAumentarCantidad(model, id, idEntidad, idUsuario, necesidadDetalle);
      return "entidadBeneficiaria/entidadBeneficiaria";
    } catch (RestClientException ex) {
      model.addAttribute(
          "mensajeError",
          "No se pudo actualizar la cantidad en este momento.");
      prepararVistaAumentarCantidad(model, id, idEntidad, idUsuario, necesidadDetalle);
      return "entidadBeneficiaria/entidadBeneficiaria";
    }
  }

  private void prepararVistaAumentarCantidad(
      Model model,
      Long idNecesidad,
      Long idEntidad,
      Long idUsuario,
      NecesidadDto necesidadDetalle) {
    model.addAttribute("idNecesidad", idNecesidad);
    model.addAttribute("idEntidad", idEntidad);
    model.addAttribute("necesidadDetalle", necesidadDetalle);
    model.addAttribute("cantidadActual", necesidadDetalle.cantidadSolicitada());
    model.addAttribute("titulo", "Mis necesidades");
    model.addAttribute("vista", "formulario");
    model.addAttribute("modo", "aumentar-cantidad");
    cargarNotificaciones(model, idUsuario);
    cargarEntidad(model, idEntidad);
  }

  @GetMapping("/entidad/notificaciones")
  public String verNotificaciones(Model model, HttpSession session) {
    Long idEntidad = idEntidadDe(session);
    Long idUsuario = idUsuarioDe(session);
    List<NotificacionDto> notificaciones = entidadesService.obtenerNotificaciones(idUsuario);
    long sinLeerCount = notificaciones.stream().filter(n -> !n.leida()).count();
    model.addAttribute("idEntidad", idEntidad);
    model.addAttribute("notificaciones", notificaciones);
    model.addAttribute("sinLeerCount", sinLeerCount);
    model.addAttribute("titulo", "Notificaciones");
    model.addAttribute("vista", "tarjeta-notificaciones");
    cargarNotificaciones(model, idUsuario);
    cargarEntidad(model, idEntidad);
    return "entidadBeneficiaria/entidadBeneficiaria";
  }

  @PostMapping("/entidad/notificaciones/{id}/leer")
  public String marcarNotificacionComoLeida(
      @PathVariable Long id,
      HttpSession session,
      RedirectAttributes redirectAttributes) {
    if (session == null || session.getAttribute(ATRIBUTO_SESION) == null) {
      return "redirect:/login";
    }
    try {
      entidadesService.marcarNotificacionComoLeida(id);
      redirectAttributes.addFlashAttribute("mensajeExito", "Notificación marcada como leída.");
    } catch (BackendNoDisponibleException | RestClientException ex) {
      redirectAttributes.addFlashAttribute(
          "mensajeError",
          "No pudimos marcar la notificación como leída en este momento. "
              + "Probá nuevamente en unos instantes.");
    }
    return "redirect:/entidad/notificaciones";
  }

  @PostMapping("/entidad/notificaciones/leer-todas")
  public String marcarTodasNotificacionesComoLeidas(
      HttpSession session,
      RedirectAttributes redirectAttributes) {
    if (session == null || session.getAttribute(ATRIBUTO_SESION) == null) {
      return "redirect:/login";
    }
    Long idUsuario = idUsuarioDe(session);
    try {
      entidadesService.marcarTodasNotificacionesComoLeidas(idUsuario);
      redirectAttributes.addFlashAttribute(
          "mensajeExito",
          "Todas las notificaciones fueron marcadas como leídas.");
    } catch (BackendNoDisponibleException | RestClientException ex) {
      redirectAttributes.addFlashAttribute(
          "mensajeError",
          "No pudimos actualizar las notificaciones en este momento. "
              + "Probá nuevamente en unos instantes.");
    }
    return "redirect:/entidad/notificaciones";
  }

  @GetMapping("/entidad/mapaDonaciones")
  public String verMapa(Model model, HttpSession session) {
    Long idEntidad = idEntidadDe(session);
    Long idUsuario = idUsuarioDe(session);
    List<CoordenadasDto> coordenadas = entidadesService.obternerCoordenadas(idEntidad);
    EntidadBeneficiariaDto entidad = entidadesService.obtenerEntidad(idEntidad);
    model.addAttribute("donacionesMapa", coordenadas);
    model.addAttribute("entidad", entidad);
    model.addAttribute("idEntidad", idEntidad);
    model.addAttribute("titulo", "Mapa de donaciones");
    model.addAttribute("vista", "mapa-donaciones");
    cargarNotificaciones(model, idUsuario);
    cargarEntidad(model, idEntidad);
    return "entidadBeneficiaria/entidadBeneficiaria";
  }

  private String extraerMensajeError(RestClientResponseException ex) {
    return ExtractorMensajeError.extraer(ex, "Ocurrió un error al procesar la solicitud.");
  }
}

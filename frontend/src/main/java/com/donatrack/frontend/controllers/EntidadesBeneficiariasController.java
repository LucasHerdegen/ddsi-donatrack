package com.donatrack.frontend.controllers;

import com.donatrack.frontend.dto.api.donaciones.EntidadBeneficiariaDto;
import com.donatrack.frontend.dto.api.donaciones.NecesidadMaterialRequestDto;
import com.donatrack.frontend.dto.vistas.*;
import com.donatrack.frontend.forms.AumentarCantidadForm;
import com.donatrack.frontend.forms.NecesidadForm;
import com.donatrack.frontend.services.DonacionesService;
import com.donatrack.frontend.services.EntidadesBeneficiariasService;
import com.donatrack.frontend.services.EntidadBeneficiariaIdResolver;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

import static com.donatrack.frontend.controllers.AuthController.ATRIBUTO_SESION;

@Controller
public class EntidadesBeneficiariasController{
    private static final Logger log = LoggerFactory.getLogger(EntidadesBeneficiariasController.class);
    private final EntidadesBeneficiariasService entidadesService;
    private final EntidadBeneficiariaIdResolver entidadIdResolver;
    private final DonacionesService donacionesService;

    public EntidadesBeneficiariasController(EntidadesBeneficiariasService entidadesService,
                                            EntidadBeneficiariaIdResolver entidadIdResolver,
                                            DonacionesService donacionesService) {
        this.entidadesService = entidadesService;
        this.entidadIdResolver = entidadIdResolver;
        this.donacionesService = donacionesService;
    }

    private void cargarNotificaciones(Model model, Long idEntidad) {

        List<NotificacionDto> notificaciones =
                entidadesService.obtenerNotificaciones(idEntidad);

        List<NotificacionDto> noLeidas = notificaciones.stream()
                .filter(n -> !n.leida())
                .toList();

        model.addAttribute("notificacionesNoLeidas", noLeidas);
        model.addAttribute(
                "hayNotificacionesNoLeidas",
                !noLeidas.isEmpty()
        );
    }

    private void cargarCategoriasYSubcategorias(Model model) {
        model.addAttribute("categorias", donacionesService.obtenerCategorias());
        model.addAttribute("todasSubcategorias", donacionesService.obtenerTodasSubcategorias());
    }


    private void cargarEntidad(Model model, Long idEntidad) {
        EntidadBeneficiariaDto entidad = entidadesService.obtenerEntidad(idEntidad);
        if (entidad != null) {
            model.addAttribute("razonSocial", entidad.razonSocial());
        }
    }

    private SubcategoriaDto buscarSubcategoriaPorNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            return null;
        }
        String buscado = nombre.trim().toLowerCase(Locale.ROOT);
        return donacionesService.obtenerTodasSubcategorias().stream()
                .filter(s -> s.nombre() != null && s.nombre().trim().toLowerCase(Locale.ROOT).equals(buscado))
                .findFirst()
                .orElse(null);
    }

    //donaciones
    @GetMapping("/entidad/donacionesAsignadas/{id}/confirmar-recepcion/reclamo")
    public String realizarReclamo(Model model,@PathVariable Long id, HttpSession session)
    {
        Long idEntidad = idEntidadDe(session);
        DonacionesAsignadasDto donacion = entidadesService.obtenerDonaciones(idEntidad).stream().filter(a->a.id().equals(id)).findFirst().orElse(null);
        model.addAttribute("id", id);
        model.addAttribute("idEntidad", idEntidad);
        model.addAttribute("vista", "formulario-reclamo");
        model.addAttribute("donacion",donacion);
        cargarNotificaciones(model, idEntidad);
        cargarEntidad(model, idEntidad);

        return "entidadBeneficiaria/entidadBeneficiaria";
    }

    @PostMapping("/entidad/donacionesAsignadas/{id}/confirmar-recepcion/reclamo")
    public String enviarReclamo(@PathVariable Long id, @RequestParam String mensaje)
    {
        //todo
        return "redirect:/entidad/donacionesAsignadas";
    }


    @GetMapping("/entidad/donacionesAsignadas")
    public String verDonaciones (Model model, HttpSession session){
        Long id = idEntidadDe(session);
        List<DonacionesAsignadasDto> donaciones=entidadesService.obtenerDonaciones(id);
        model.addAttribute("idEntidad", id);
        model.addAttribute("vista", "donaciones");
        model.addAttribute("donaciones",donaciones);
        cargarNotificaciones(model, id);
        cargarEntidad(model, id);

        return "entidadBeneficiaria/entidadBeneficiaria";
    }

    @GetMapping("/entidad/donaciones/{id}/confirmar-recepcion")
    public String mostrarFormularioRecepcion(@PathVariable Long id, Model model, HttpSession session) {
        Long idEntidad = idEntidadDe(session);

        model.addAttribute("vista", "imagenes");
        DonacionesAsignadasDto donacion = entidadesService.obtenerDonaciones(idEntidad).stream().filter(a->a.id().equals(id)).findFirst().orElse(null);
        model.addAttribute("donacion", donacion);
        model.addAttribute("idEntidad", idEntidad);
        cargarNotificaciones(model, idEntidad);
        cargarEntidad(model, idEntidad);
        return "entidadBeneficiaria/entidadBeneficiaria";
    }

    @PostMapping("/entidad/donaciones/{id}/recepcion")
    public String confirmarRecepcion(@PathVariable Long id, @RequestParam("fotos") MultipartFile[] fotos) {
        try {
            entidadesService.confirmacionDeDonacion(id, fotos);
        } catch (Exception e) {
            log.warn("Error al confirmar recepción de donación {}: {}", id, e.getMessage(), e);
        }

        return "redirect:/entidad/donacionesAsignadas";
    }

    //necesidades
    @GetMapping("/entidad/necesidades")
    public String verNecesitdades (Model model, HttpSession session){
        Long id = idEntidadDe(session);
        List<NecesidadDto> necesidades;
        try {
            necesidades = entidadesService.obtenerNecesidades(id);
        } catch (Exception e) {
            necesidades = List.of();
        }
        model.addAttribute("necesidades", necesidades);
        model.addAttribute("idEntidad", id);
        model.addAttribute("titulo","Listado de Necesidades");
        model.addAttribute("vista", "lista");
        cargarNotificaciones(model, id);
        cargarEntidad(model, id);

        return "entidadBeneficiaria/entidadBeneficiaria";
    }

    private Long idEntidadDe(HttpSession session) {
        SesionUsuario sesion = session == null ? null : (SesionUsuario) session.getAttribute(ATRIBUTO_SESION);
        if (sesion == null || sesion.id() == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        return entidadIdResolver.resolver(sesion.id());
    }

    @PostMapping("/entidad/necesidades/{id}/eliminar")
    public String eliminarNecesidad(@PathVariable Long id, HttpSession session) {
        Long idEntidad = idEntidadDe(session);

        entidadesService.eliminarNecesidad(id,idEntidad);

        return "redirect:/entidad/necesidades";
    }

    @GetMapping("/entidad/necesidades/{id}/editar")
    public String mostrarFormularioEdicion(@PathVariable Long id, Model model, HttpSession session) {
        Long idEntidad = idEntidadDe(session);

        NecesidadDto necesidad=entidadesService.obtenerNecesidades(idEntidad).stream().filter(a->a.id().equals(id)).findFirst().orElse(null);

        if (necesidad == null) {
            return "redirect:/entidad/necesidades";
        }

        NecesidadForm form = new NecesidadForm();
        form.setNombre(necesidad.nombre());
        form.setDescripcion(necesidad.descripcion());
        form.setSubcategoria(necesidad.subCategoria() != null ? necesidad.subCategoria().nombre() : null);

        String categoriaNombre = null;
        if (necesidad.subCategoria() != null) {
            if (necesidad.subCategoria().categoria() != null) {
                categoriaNombre = necesidad.subCategoria().categoria().nombre();
            }
            if (categoriaNombre == null) {
                SubcategoriaDto sub = buscarSubcategoriaPorNombre(necesidad.subCategoria().nombre());
                if (sub != null && sub.categoria() != null) {
                    categoriaNombre = sub.categoria().nombre();
                }
            }
        }
        form.setCategoria(categoriaNombre);

        form.setCantidadSolicitada(necesidad.cantidadSolicitada());
        form.setEsUrgente(necesidad.esUrgente());
        form.setEsRecurrente(necesidad.esRecurrente());
        form.setPeriodicidad(necesidad.periodicidad() != null ? necesidad.periodicidad() : "SEMANAL");

        model.addAttribute("necesidad", form);
        model.addAttribute("idEntidad", idEntidad);
        model.addAttribute("idNecesidad", necesidad.id());
        model.addAttribute("idCat", necesidad.subCategoria() != null ? necesidad.subCategoria().id() : null);
        model.addAttribute("vista", "formulario");
        model.addAttribute("modo", "editar");
        cargarCategoriasYSubcategorias(model);
        cargarNotificaciones(model, idEntidad);
        cargarEntidad(model, idEntidad);

        return "entidadBeneficiaria/entidadBeneficiaria";
    }

    @PostMapping("/entidad/necesidades/{id}/editar")
    public String enviarNecesidadEdicion(@Valid @ModelAttribute("necesidad") NecesidadForm form,
                                         BindingResult result,
                                         @PathVariable Long id,
                                         @RequestParam(required = false) Long idCat,
                                         Model model, HttpSession session) {
        Long idEntidad = idEntidadDe(session);

        SubcategoriaDto subcategoriaSeleccionada = buscarSubcategoriaPorNombre(form.getSubcategoria());
        if (!result.hasErrors() && subcategoriaSeleccionada == null) {
            result.rejectValue("subcategoria", "subcategoria.invalida", "Seleccioná una subcategoría válida de la lista");
        } else if (!result.hasErrors() && subcategoriaSeleccionada != null && form.getCategoria() != null && !form.getCategoria().isBlank()) {
            if (subcategoriaSeleccionada.categoria() != null && subcategoriaSeleccionada.categoria().nombre() != null
                    && !subcategoriaSeleccionada.categoria().nombre().equalsIgnoreCase(form.getCategoria().trim())) {
                result.rejectValue("subcategoria", "subcategoria.invalida", "La subcategoría seleccionada no pertenece a la categoría elegida");
            }
        }

        if (result.hasErrors()) {
            model.addAttribute("idNecesidad", id);
            model.addAttribute("idEntidad", idEntidad);
            model.addAttribute("idCat", idCat);
            model.addAttribute("vista", "formulario");
            model.addAttribute("modo", "editar");
            cargarCategoriasYSubcategorias(model);
            cargarNotificaciones(model, idEntidad);
            cargarEntidad(model, idEntidad);

            return "entidadBeneficiaria/entidadBeneficiaria";
        }

        CategoriaDto categoriaDto = subcategoriaSeleccionada.categoria();
        SubcategoriDto subCategoria = new SubcategoriDto(
                subcategoriaSeleccionada.id(),
                subcategoriaSeleccionada.nombre(),
                categoriaDto
        );

        NecesidadDto necesidadDto = new NecesidadDto(
                id,
                form.getNombre(),
                form.getDescripcion(),
                0,
                form.getCantidadSolicitada(),
                form.isEsUrgente(),
                LocalDate.now(),
                subCategoria,
                form.isEsRecurrente()
        );

        entidadesService.editarNecesidad(necesidadDto,idEntidad);

        return "redirect:/entidad/necesidades";
    }

    @GetMapping("/entidad/necesidades/nueva")
    public String nuevaNecesidad(Model model, HttpSession session) {
        Long id = idEntidadDe(session);
        model.addAttribute("necesidad", new NecesidadForm());
        model.addAttribute("idEntidad", id);
        model.addAttribute("vista", "formulario");
        model.addAttribute("modo", "crear");
        cargarCategoriasYSubcategorias(model);
        cargarNotificaciones(model, id);
        cargarEntidad(model, id);

        return "entidadBeneficiaria/entidadBeneficiaria";
    }

    @PostMapping("/entidad/necesidades/nueva")
    public String crearNecesidad(@Valid @ModelAttribute("necesidad") NecesidadForm form, BindingResult result,Model model, HttpSession session) {
        Long id = idEntidadDe(session);

        SubcategoriaDto subcategoriaSeleccionada = buscarSubcategoriaPorNombre(form.getSubcategoria());
        if (!result.hasErrors() && subcategoriaSeleccionada == null) {
            result.rejectValue("subcategoria", "subcategoria.invalida", "Seleccioná una subcategoría válida de la lista");
        } else if (!result.hasErrors() && subcategoriaSeleccionada != null && form.getCategoria() != null && !form.getCategoria().isBlank()) {
            if (subcategoriaSeleccionada.categoria() != null && subcategoriaSeleccionada.categoria().nombre() != null
                    && !subcategoriaSeleccionada.categoria().nombre().equalsIgnoreCase(form.getCategoria().trim())) {
                result.rejectValue("subcategoria", "subcategoria.invalida", "La subcategoría seleccionada no pertenece a la categoría elegida");
            }
        }

        if (result.hasErrors()) {
            model.addAttribute("idEntidad", id);
            model.addAttribute("vista", "formulario");
            model.addAttribute("modo", "crear");
            cargarCategoriasYSubcategorias(model);
            cargarNotificaciones(model, id);
            cargarEntidad(model, id);

            return "entidadBeneficiaria/entidadBeneficiaria";
        }

        NecesidadMaterialRequestDto.SubcategoriaRefDto subcategoriaRef =
                new NecesidadMaterialRequestDto.SubcategoriaRefDto(
                        subcategoriaSeleccionada.id(),
                        subcategoriaSeleccionada.nombre());

        NecesidadMaterialRequestDto requestDto = NecesidadMaterialRequestDto.builder()
                .nombre(form.getNombre())
                .descripcion(form.getDescripcion())
                .subcategoria(subcategoriaRef)
                .cantidadSolicitada(form.getCantidadSolicitada())
                .esUrgente(form.isEsUrgente())
                .esRecurrente(form.isEsRecurrente())
                .periodicidad(form.isEsRecurrente()
                        ? (form.getPeriodicidad() != null && !form.getPeriodicidad().isBlank() ? form.getPeriodicidad() : "SEMANAL")
                        : null)
                .fecha(LocalDate.now())
                .build();

        try {
            entidadesService.crearNecesidad(requestDto, id);
        } catch (RuntimeException ex) {
            result.reject("necesidad.crear.error", "No se pudo crear la necesidad. Intentá de nuevo.");
            model.addAttribute("idEntidad", id);
            model.addAttribute("vista", "formulario");
            model.addAttribute("modo", "crear");
            cargarCategoriasYSubcategorias(model);
            cargarNotificaciones(model, id);
            cargarEntidad(model, id);
            return "entidadBeneficiaria/entidadBeneficiaria";
        }

        return "redirect:/entidad/necesidades";
    }

    @GetMapping("/entidad/necesidades/{id}/aumentar-cantidad")
    public String mostrarFormularioAumentarCantidad(@PathVariable Long id, Model model, HttpSession session) {
        Long idEntidad = idEntidadDe(session);

        NecesidadDto necesidad = entidadesService.obtenerNecesidades(idEntidad)
                .stream()
                .filter(a -> a.id().equals(id))
                .findFirst()
                .orElse(null);

        if (necesidad == null) {
            return "redirect:/entidad/necesidades";
        }

        AumentarCantidadForm form = new AumentarCantidadForm();
        form.setCantidadSolicitada(necesidad.cantidadSolicitada() + 1);

        model.addAttribute("necesidad", form);
        model.addAttribute("cantidadActual", necesidad.cantidadSolicitada());
        model.addAttribute("idEntidad", idEntidad);
        model.addAttribute("idNecesidad", necesidad.id());
        model.addAttribute("vista", "formulario");
        model.addAttribute("modo", "aumentar-cantidad");
        cargarNotificaciones(model, idEntidad);
        cargarEntidad(model, idEntidad);

        return "entidadBeneficiaria/entidadBeneficiaria";
    }

    @PostMapping("/entidad/necesidades/{id}/aumentar-cantidad")
    public String enviarAumentarCantidad(@Valid @ModelAttribute("necesidad") AumentarCantidadForm form,
                                         BindingResult result,
                                         @PathVariable Long id,
                                         Model model, HttpSession session) {
        Long idEntidad = idEntidadDe(session);

        NecesidadDto necesidadActual = entidadesService.obtenerNecesidades(idEntidad)
                .stream()
                .filter(a -> a.id().equals(id))
                .findFirst()
                .orElse(null);

        if (necesidadActual == null) {
            return "redirect:/entidad/necesidades";
        }

        int cantidadActual = necesidadActual.cantidadSolicitada();
        if (!result.hasErrors() && form.getCantidadSolicitada() <= cantidadActual) {
            result.rejectValue(
                    "cantidadSolicitada",
                    "aumentar.cantidad.invalida",
                    "La nueva cantidad debe ser mayor a la actual (" + cantidadActual + ")");
        }

        if (result.hasErrors()) {
            model.addAttribute("idNecesidad", id);
            model.addAttribute("idEntidad", idEntidad);
            model.addAttribute("cantidadActual", cantidadActual);
            model.addAttribute("vista", "formulario");
            model.addAttribute("modo", "aumentar-cantidad");
            cargarNotificaciones(model, idEntidad);
            cargarEntidad(model, idEntidad);
            return "entidadBeneficiaria/entidadBeneficiaria";
        }

        try {
            entidadesService.aumentarCantidadNecesidad(id, idEntidad, form.getCantidadSolicitada());
        } catch (RuntimeException ex) {
            result.reject("aumentar.cantidad.error", "No se pudo actualizar la cantidad. Intentá de nuevo.");
            model.addAttribute("idNecesidad", id);
            model.addAttribute("idEntidad", idEntidad);
            model.addAttribute("cantidadActual", cantidadActual);
            model.addAttribute("vista", "formulario");
            model.addAttribute("modo", "aumentar-cantidad");
            cargarNotificaciones(model, idEntidad);
            cargarEntidad(model, idEntidad);
            return "entidadBeneficiaria/entidadBeneficiaria";
        }

        return "redirect:/entidad/necesidades";
    }

    //notificacion
    @GetMapping("/entidad/notificaciones")
    public String verNotificaciones(Model model, HttpSession session)
    {
        Long id = idEntidadDe(session);
        List<NotificacionDto> notificaciones = entidadesService.obtenerNotificaciones(id);
        long sinLeerCount = notificaciones.stream().filter(n -> !n.leida()).count();
        model.addAttribute("notificaciones", notificaciones);
        model.addAttribute("sinLeerCount", sinLeerCount);
        model.addAttribute("vista", "tarjeta-notificaciones");
        cargarNotificaciones(model, id);
        cargarEntidad(model, id);

        return "entidadBeneficiaria/entidadBeneficiaria";
    }

    @PostMapping("/entidad/notificaciones/{id}/leer")
    public String marcarNotificacionComoLeida(@PathVariable Long id, HttpSession session)
    {
        if (session == null || session.getAttribute(AuthController.ATRIBUTO_SESION) == null) {
            return "redirect:/login";
        }
        entidadesService.marcarNotificacionComoLeida(id);
        return "redirect:/entidad/notificaciones";
    }

    @PostMapping("/entidad/notificaciones/leer-todas")
    public String marcarTodasNotificacionesComoLeidas(HttpSession session)
    {
        if (session == null || session.getAttribute(AuthController.ATRIBUTO_SESION) == null) {
            return "redirect:/login";
        }
        Long idEntidad = idEntidadDe(session);
        entidadesService.marcarTodasNotificacionesComoLeidas(idEntidad);
        return "redirect:/entidad/notificaciones";
    }
    //Mapa
    @GetMapping("/entidad/mapaDonaciones")
    public String verMapa(Model model, HttpSession session)
    {
        Long id = idEntidadDe(session);
        List<CoordenadasDto> coordenadas = entidadesService.obternerCoordenadas(id);
        EntidadBeneficiariaDto entidad = entidadesService.obtenerEntidad(id);
        model.addAttribute("donacionesMapa", coordenadas);
        model.addAttribute("entidad", entidad);
        model.addAttribute("idEntidad", id);
        model.addAttribute("vista", "mapa-donaciones");
        cargarNotificaciones(model, id);
        cargarEntidad(model, id);
        return "entidadBeneficiaria/entidadBeneficiaria";
    }
}

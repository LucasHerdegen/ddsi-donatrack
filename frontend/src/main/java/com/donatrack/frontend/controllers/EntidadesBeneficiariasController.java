package com.donatrack.frontend.controllers;

import com.donatrack.frontend.dto.api.donaciones.EntidadBeneficiariaDto;
import com.donatrack.frontend.dto.api.donaciones.NecesidadMaterialRequestDto;
import com.donatrack.frontend.dto.vistas.*;
import com.donatrack.frontend.forms.NecesidadForm;
import com.donatrack.frontend.services.EntidadesBeneficiariasService;
import com.donatrack.frontend.services.EntidadBeneficiariaIdResolver;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

import static com.donatrack.frontend.controllers.AuthController.ATRIBUTO_SESION;

@Controller
public class EntidadesBeneficiariasController{
    private final EntidadesBeneficiariasService entidadesService;
    private final EntidadBeneficiariaIdResolver entidadIdResolver;

    public EntidadesBeneficiariasController(EntidadesBeneficiariasService entidadesService,
                                            EntidadBeneficiariaIdResolver entidadIdResolver) {
        this.entidadesService = entidadesService;
        this.entidadIdResolver = entidadIdResolver;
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
        return "entidadBeneficiaria/entidadBeneficiaria";
    }

    @PostMapping("/entidad/donaciones/{id}/recepcion")
    public String confirmarRecepcion(@PathVariable Long id, @RequestParam("fotos") MultipartFile[] fotos) {
        entidadesService.confirmacionDeDonacion(id,fotos);

        return "redirect:/entidad/donacionesAsignadas";
    }

    //necesidades
    @GetMapping("/entidad/necesidades")
    public String verNecesitdades (Model model, HttpSession session){
        Long id = idEntidadDe(session);
        List<NecesidadDto> necesidades=entidadesService.obtenerNecesidades(id);
        model.addAttribute("necesidades",necesidades);
        model.addAttribute("idEntidad", id);
        model.addAttribute("titulo","Listado de Necesidades");
        model.addAttribute("vista", "lista");
        cargarNotificaciones(model, id);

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

        NecesidadForm form = new NecesidadForm();
        form.setNombre(necesidad.nombre());
        form.setDescripcion(necesidad.descripcion());
        form.setNombreCat(necesidad.subCategoria().nombre());
        form.setEsUrgente(necesidad.esUrgente());
        form.setEsRecurrente(necesidad.esRecurrente());

        model.addAttribute("necesidad", form);
        model.addAttribute("idEntidad", idEntidad);
        model.addAttribute("idNecesidad", necesidad.id());
        model.addAttribute("idCat", necesidad.subCategoria().id());
        model.addAttribute("vista", "formulario");
        model.addAttribute("modo", "editar");
        cargarNotificaciones(model, idEntidad);

        return "entidadBeneficiaria/entidadBeneficiaria";
    }

    @PostMapping("/entidad/necesidades/{id}/editar")
    public String enviarNecesidadEdicion(@Valid @ModelAttribute("necesidad") NecesidadForm form,
                                         BindingResult result,
                                         @PathVariable Long id,
                                         @RequestParam Long idCat,
                                         Model model, HttpSession session) {
        Long idEntidad = idEntidadDe(session);


        if (result.hasErrors()) {
            model.addAttribute("idNecesidad", id);
            model.addAttribute("idEntidad", idEntidad);
            model.addAttribute("idCat", idCat);
            model.addAttribute("vista", "formulario");
            model.addAttribute("modo", "editar");

            cargarNotificaciones(model, idEntidad);

            return "entidadBeneficiaria/entidadBeneficiaria";
        }
        SubcategoriDto subCategoria = new SubcategoriDto(
                idCat,
                form.getNombreCat()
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
        cargarNotificaciones(model, id);

        return "entidadBeneficiaria/entidadBeneficiaria";
    }

    @PostMapping("/entidad/necesidades/nueva")
    public String crearNecesidad(@Valid @ModelAttribute("necesidad") NecesidadForm form, BindingResult result,Model model, HttpSession session) {
        Long id = idEntidadDe(session);

        if (result.hasErrors()) {
            model.addAttribute("idEntidad", id);
            model.addAttribute("vista", "formulario");
            model.addAttribute("modo", "crear");

            cargarNotificaciones(model, id);

            return "entidadBeneficiaria/entidadBeneficiaria";
        }

        Long idSubcategoria = entidadesService.obtenerIdSubcategoria(form.getNombreCat());

        NecesidadMaterialRequestDto.SubcategoriaRefDto subcategoriaRef =
                new NecesidadMaterialRequestDto.SubcategoriaRefDto(idSubcategoria, form.getNombreCat());

        NecesidadMaterialRequestDto requestDto = NecesidadMaterialRequestDto.builder()
                .nombre(form.getNombre())
                .descripcion(form.getDescripcion())
                .subcategoria(subcategoriaRef)
                .cantidadSolicitada(form.getCantidadSolicitada())
                .esUrgente(form.isEsUrgente())
                .esRecurrente(form.isEsRecurrente())
                .fecha(LocalDate.now())
                .build();

        entidadesService.crearNecesidad(requestDto, id);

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

        NecesidadForm form = new NecesidadForm();
        form.setCantidadSolicitada(necesidad.cantidadSolicitada());

        model.addAttribute("necesidad", form);
        model.addAttribute("idEntidad", idEntidad);
        model.addAttribute("idNecesidad", necesidad.id());
        model.addAttribute("vista", "formulario");
        model.addAttribute("modo", "aumentar-cantidad");
        cargarNotificaciones(model, idEntidad);

        return "entidadBeneficiaria/entidadBeneficiaria";
    }

    @PostMapping("/entidad/necesidades/{id}/aumentar-cantidad")
    public String enviarAumentarCantidad(@Valid @ModelAttribute("necesidad") NecesidadForm form,
                                         BindingResult result,
                                         @PathVariable Long id,
                                         Model model, HttpSession session) {
        Long idEntidad = idEntidadDe(session);

        if (result.hasErrors()) {
            model.addAttribute("idNecesidad", id);
            model.addAttribute("idEntidad", idEntidad);
            model.addAttribute("vista", "formulario");
            model.addAttribute("modo", "aumentar-cantidad");
            cargarNotificaciones(model, idEntidad);
            return "entidadBeneficiaria/entidadBeneficiaria";
        }

        entidadesService.aumentarCantidadNecesidad(id, idEntidad, form.getCantidadSolicitada());

        return "redirect:/entidad/necesidades";
    }

    //notificacion
    @GetMapping("/entidad/notificaciones")
    public String verNotificaciones(Model model, HttpSession session)
    {
        Long id = idEntidadDe(session);
        List<NotificacionDto>notificaciones=entidadesService.obtenerNotificaciones(id);
        model.addAttribute("notificaciones",notificaciones);
        model.addAttribute("vista", "tarjeta-notificaciones");
        cargarNotificaciones(model, id);

        return "entidadBeneficiaria/entidadBeneficiaria";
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
        return "entidadBeneficiaria/entidadBeneficiaria";
    }
}

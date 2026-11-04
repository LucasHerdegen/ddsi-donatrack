package com.donatrack.frontend.controllers;

import com.donatrack.frontend.config.SeguridadUtil;
import com.donatrack.frontend.dto.api.donaciones.DonanteQuery;
import com.donatrack.frontend.dto.api.donaciones.PaginaDeDonantes;
import com.donatrack.frontend.dto.vistas.MetricasDonanteDto;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.services.DonanteService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
public class DonanteController {

    private final DonanteService donanteService;

    public DonanteController(DonanteService donanteService)
    {
        this.donanteService = donanteService;
    }

    @GetMapping("/donantes")
    public String obtenerVistaDonantes(HttpSession session,
                                       @RequestParam(defaultValue = "1") String page,
                                       @RequestParam(defaultValue = "6") String size,
                                       @ModelAttribute("query") DonanteQuery query,
                                       BindingResult bindingResult,
                                       Model model)
    {
        if (!SeguridadUtil.esAdmin(session)) {
            return "redirect:/forbidden";
        }

        model.addAttribute("titulo", "Donantes");

        if (query == null) {
            query = new DonanteQuery();
        }

        int paginaValida = parsearEntero(page, 1);
        int tamanoValido = parsearEntero(size, 6);
        query.setPage(paginaValida);
        query.setSize(tamanoValido);

        PaginaDeDonantes paginaDonantes = donanteService.obtenerDontantes(query);
        model.addAttribute("donantes", paginaDonantes.content());
        model.addAttribute("totalPages", paginaDonantes.totalPages());
        model.addAttribute("currentPage", paginaValida);

        return "donantes/donantes";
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
    public String importarDonantes(HttpSession session,
                                   @RequestParam("file") MultipartFile file,
                                   RedirectAttributes redirectAttributes) {
        if (!SeguridadUtil.esAdmin(session)) {
            return "redirect:/forbidden";
        }

        try {
            donanteService.importarDonantesPorCsv(file);
            redirectAttributes.addFlashAttribute("mensajeExito", "El archivo CSV se envió a procesar correctamente.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensajeError", "Error al importar el archivo CSV: " + e.getMessage());
        }

        return "redirect:/donantes";
    }

    @GetMapping("/donantes/{donanteId}")
    public String obtenerVistaDonante(HttpSession session,
                                      @PathVariable Long donanteId,
                                      Model model)
    {
        if (!SeguridadUtil.esAdmin(session)) {
            return "redirect:/forbidden";
        }

        model.addAttribute("titulo", "Perfil Donante");
        model.addAttribute("datos_usuario", donanteService.obtenerDonantePorId(donanteId));
        model.addAttribute("datos_incentivos", donanteService.obtenerMetricasDeDonante(donanteId));

        return "donantes/perfil";
    }

    @GetMapping("/mi-impacto")
    public String obtenerVistaMiImpacto(HttpSession session, Model model)
    {
        SesionUsuario sesion = (SesionUsuario) session.getAttribute(AuthController.ATRIBUTO_SESION);
        if (sesion == null) {
            return "redirect:/login";
        }
        if (!SeguridadUtil.esDonante(session)) {
            return "redirect:/forbidden";
        }

        Optional<MetricasDonanteDto> metricas = donanteService.buscarMetricasDeDonante(sesion.id());

        model.addAttribute("titulo", "Mi Impacto");
        model.addAttribute("usuarioNombre", sesion.username());
        model.addAttribute("metricasDisponibles", metricas.isPresent());
        model.addAttribute("datos_incentivos", metricas.orElse(null));
        model.addAttribute("contenido", "donantes/mi-impacto");

        return "layout/base";
    }

}

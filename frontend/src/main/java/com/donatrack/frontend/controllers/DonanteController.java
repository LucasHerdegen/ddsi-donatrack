package com.donatrack.frontend.controllers;

import com.donatrack.frontend.config.SeguridadUtil;
import com.donatrack.frontend.dto.api.donaciones.DonanteQuery;
import com.donatrack.frontend.dto.api.donaciones.PaginaDeDonantes;
import com.donatrack.frontend.services.DonanteService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class DonanteController {

    private final DonanteService donanteService;

    public DonanteController(DonanteService donanteService)
    {
        this.donanteService = donanteService;
    }

    @GetMapping("/donantes")
    public String obtenerVistaDonantes(HttpSession session,
                                       @ModelAttribute("query") DonanteQuery query,
                                       Model model)
    {
        if (!SeguridadUtil.esAdmin(session)) {
            return "redirect:/forbidden";
        }

        model.addAttribute("titulo", "Donantes");

        if (query.getPage() == null || query.getPage() < 1) {
            query.setPage(1);
        }
        if (query.getSize() == null || query.getSize() < 1) {
            query.setSize(6);
        }

        PaginaDeDonantes paginaDonantes = donanteService.obtenerDontantes(query);
        model.addAttribute("donantes", paginaDonantes.content());
        model.addAttribute("totalPages", paginaDonantes.totalPages());
        model.addAttribute("currentPage", query.getPage());

        return "donantes/donantes";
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

}

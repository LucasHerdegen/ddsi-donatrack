package com.donatrack.frontend.controllers;

import com.donatrack.frontend.config.SeguridadUtil;
import com.donatrack.frontend.dto.api.logistica.CamionQuery;
import com.donatrack.frontend.dto.api.logistica.PaginaDeCamiones;
import com.donatrack.frontend.dto.vistas.CamionDto;
import com.donatrack.frontend.exceptions.NotFoundException;
import com.donatrack.frontend.forms.CamionForm;
import com.donatrack.frontend.services.CamionesService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class CamionController {

    private final CamionesService camionesService;

    public CamionController(CamionesService camionesService)
    {
        this.camionesService = camionesService;
    }

    @GetMapping({"/camiones", "/admin/camiones"})
    public String obtenerCamiones(HttpSession session,
                                  @RequestParam(defaultValue = "1") String page,
                                  @RequestParam(defaultValue = "6") String size,
                                  @ModelAttribute("query") CamionQuery query,
                                  BindingResult bindingResult,
                                  Model model)
    {
        if (!SeguridadUtil.esAdmin(session)) {
            return "redirect:/forbidden";
        }

        model.addAttribute("titulo", "Camiones");

        if (query == null) {
            query = new CamionQuery();
        }

        int paginaValida = parsearEntero(page, 1);
        int tamanoValido = parsearEntero(size, 6);
        query.setPage(paginaValida);
        query.setSize(tamanoValido);

        PaginaDeCamiones paginaCamiones = camionesService.obtenerCamiones(query);
        model.addAttribute("camiones", paginaCamiones.content());
        model.addAttribute("totalPages", paginaCamiones.totalPages());
        model.addAttribute("currentPage", paginaValida);

        return "camiones/camiones";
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

    @GetMapping("/camiones/{camionId}")
    public String obtenerCamion(HttpSession session, @PathVariable String camionId, Model model)
    {
        if (!SeguridadUtil.esAdmin(session)) {
            return "redirect:/forbidden";
        }

        CamionDto camionDto = camionesService.obtenerCamion(camionId);

        if (camionDto == null)
            throw new NotFoundException("No se ha encontrado el camion con ID" + camionId);

        model.addAttribute("titulo", "Camion");
        model.addAttribute("camionId", camionId);
        model.addAttribute("camion",  camionDto);

        return "camiones/camion";
    }

    @GetMapping("/camiones/nuevo")
    public String obtenerFormularioCreacionCamion(HttpSession session, Model model)
    {
        if (!SeguridadUtil.esAdmin(session)) {
            return "redirect:/forbidden";
        }

        model.addAttribute("titulo", "Nuevo Camion");
        model.addAttribute("camionId", null);
        model.addAttribute("camion", new CamionForm());

        return "camiones/camion";
    }

    @PostMapping("/camiones")
    public String crearCamion(HttpSession session,
                              @Valid @ModelAttribute("camion") CamionForm camionForm,
                              BindingResult bindingResult,
                              Model model)
    {
        if (!SeguridadUtil.esAdmin(session)) {
            return "redirect:/forbidden";
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("titulo", "Nuevo Camion");
            model.addAttribute("camionId", null);
            return "camiones/camion";
        }

        camionesService.crearCamion(camionForm);

        return "redirect:/camiones";
    }

    @PutMapping("/camiones/{camionId}")
    public String modificarCamion(HttpSession session,
                                  @PathVariable String camionId,
                                  @Valid @ModelAttribute("camion") CamionForm camionForm,
                                  BindingResult bindingResult,
                                  Model model)
    {
        if (!SeguridadUtil.esAdmin(session)) {
            return "redirect:/forbidden";
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("titulo", "Modificar Camion");
            model.addAttribute("camionId", camionId);
            return "camiones/camion";
        }

        camionesService.modificarCamion(camionId, camionForm);

        return "redirect:/camiones";
    }

    @DeleteMapping("/camiones/{camionId}")
    public String eliminarCamion(HttpSession session, @PathVariable String camionId)
    {
        if (!SeguridadUtil.esAdmin(session)) {
            return "redirect:/forbidden";
        }

        camionesService.eliminarCamion(camionId);

        return "redirect:/camiones";
    }

}

package com.donatrack.frontend.controllers;

import com.donatrack.frontend.config.SeguridadUtil;
import com.donatrack.frontend.dto.vistas.CamionDto;
import com.donatrack.frontend.exceptions.NotFoundException;
import com.donatrack.frontend.forms.CamionForm;
import com.donatrack.frontend.services.CamionesService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class CamionController {

    private final CamionesService camionesService;

    public CamionController(CamionesService camionesService)
    {
        this.camionesService = camionesService;
    }

    @GetMapping("/camiones")
    public String obtenerCamiones(HttpSession session, Model model)
    {
        if (!SeguridadUtil.esAdmin(session)) {
            return "redirect:/forbidden";
        }

        model.addAttribute("titulo", "Camiones");
        model.addAttribute("camiones", camionesService.obtenerCamiones());

        return "camiones/camiones";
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
    public String crearCamion(HttpSession session, @ModelAttribute CamionForm camionForm)
    {
        if (!SeguridadUtil.esAdmin(session)) {
            return "redirect:/forbidden";
        }

        camionesService.crearCamion(camionForm);

        return "redirect:/camiones";
    }

    @PutMapping("/camiones/{camionId}")
    public String modificarCamion(HttpSession session, @PathVariable String camionId, @ModelAttribute CamionForm camionForm)
    {
        if (!SeguridadUtil.esAdmin(session)) {
            return "redirect:/forbidden";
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

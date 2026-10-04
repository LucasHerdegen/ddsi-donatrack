package com.donatrack.frontend.controllers;

import com.donatrack.frontend.dto.vistas.CamionDto;
import com.donatrack.frontend.exceptions.NotFoundException;
import com.donatrack.frontend.forms.CamionForm;
import com.donatrack.frontend.services.CamionesService;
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
    public String obtenerCamiones(Model model)
    {
        model.addAttribute("titulo", "Camiones");
        model.addAttribute("camiones", camionesService.obtenerCamiones());

        return "camiones/camiones";
    }

    @GetMapping("/camiones/{camionId}")
    public String obtenerCamion(@PathVariable String camionId, Model model)
    {
        CamionDto camionDto = camionesService.obtenerCamion(camionId);

        if (camionDto == null)
            throw new NotFoundException("No se ha encontrado el camion con ID" + camionId);

        model.addAttribute("titulo", "Camion");
        model.addAttribute("camionId", camionId);
        model.addAttribute("camion",  camionDto);

        return "camiones/camion";
    }

    @GetMapping("/camiones/nuevo")
    public String obtenerFormularioCreacionCamion(Model model)
    {
        model.addAttribute("titulo", "Nuevo Camion");
        model.addAttribute("camionId", null);
        model.addAttribute("camion", new CamionForm());

        return "camiones/camion";
    }



    @PostMapping("/camiones")
    public String crearCamion(@ModelAttribute CamionForm camionForm)
    {
        camionesService.crearCamion(camionForm);

        return "redirect:/camiones";
    }

    @PutMapping("/camiones/{camionId}")
    public String modificarCamion(@PathVariable String camionId, @ModelAttribute CamionForm camionForm)
    {
        camionesService.modificarCamion(camionId, camionForm);

        return "redirect:/camiones";
    }



    @DeleteMapping("/camiones/{camionId}")
    public String eliminarCamion(@PathVariable String camionId)
    {
        camionesService.eliminarCamion(camionId);

        return "redirect:/camiones";
    }

}

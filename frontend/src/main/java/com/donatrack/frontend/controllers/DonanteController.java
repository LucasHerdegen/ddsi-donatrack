package com.donatrack.frontend.controllers;

import com.donatrack.frontend.dto.vistas.TipoDonante;
import com.donatrack.frontend.services.DonanteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

@Controller
public class DonanteController {

    private final DonanteService donanteService;

    public DonanteController(DonanteService donanteService)
    {
        this.donanteService = donanteService;
    }




    @GetMapping("/donantes")
    public String obtenerVistaDonantes(@RequestParam(defaultValue = "1", name = "page") Long pagina,
                                       @RequestParam(defaultValue = "", name = "query") String query,
                                       @RequestParam(required = false, name = "tipo") TipoDonante tipoDonante,
                                       Model model)
    {
        model.addAttribute("titulo", "Donantes");
        
        model.addAttribute("donantes", donanteService.obtenerDontantes(pagina, query, tipoDonante));
        model.addAttribute("totalPages", donanteService.obtenerTotalPaginas(query, tipoDonante));
        model.addAttribute("currentPage", pagina);

        model.addAttribute("query", query);
        model.addAttribute("tipo", tipoDonante != null ? tipoDonante.name() : "");

        return "donantes/donantes";
    }

    @PostMapping("/donantes")
    public String importarDonantes(@RequestParam("file") MultipartFile file) {
        // TODO: Completar con el tema de la subida del archivo
        return "redirect:/donantes";
    }


    @GetMapping("/donantes/{donanteId}")
    public String obtenerVistaDonante(@PathVariable Long donanteId, Model model)
    {
        model.addAttribute("titulo", "Perfil Donante");
        model.addAttribute("datos_usuario", donanteService.obtenerDonantePorId(donanteId));
        model.addAttribute("datos_incentivos", donanteService.obtenerMetricasDeDonante(donanteId));

        return "donantes/perfil";
    }


}

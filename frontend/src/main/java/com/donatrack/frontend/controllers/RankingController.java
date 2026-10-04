package com.donatrack.frontend.controllers;

import com.donatrack.frontend.dto.vistas.DonanteRankingDto;
import com.donatrack.frontend.services.RankingService;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class RankingController {

    private final RankingService rankingService;

    public RankingController(RankingService rankingService) {
        this.rankingService = rankingService;
    }

    @GetMapping("/rankings/{mes}/{anio}")
    public String obtenerVistaRanking(
            @PathVariable Long mes,
            @PathVariable Long anio,
            @RequestParam(defaultValue = "1") Long page,
            Model model) {
        
        List<DonanteRankingDto> donantes = rankingService.obtenerRanking(anio, mes, page);

        int totalPages = rankingService.obtenerTotalPaginas(anio, mes);
        totalPages = totalPages == 0 ? 1 : totalPages;


        model.addAttribute("titulo", "Ranking de Donantes");
        model.addAttribute("donante", donantes);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("mes", mes);
        model.addAttribute("anio", anio);

        return "ranking/ranking";
    }

}

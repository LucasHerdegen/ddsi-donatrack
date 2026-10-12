package com.donatrack.frontend.controllers;

import com.donatrack.frontend.dto.vistas.DonanteRankingDto;
import com.donatrack.frontend.dto.vistas.RankingExistenteDto;
import com.donatrack.frontend.services.RankingService;

import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class RankingController {

    private final RankingService rankingService;

    public RankingController(RankingService rankingService) {
        this.rankingService = rankingService;
    }

    @GetMapping("/rankings")
    public String obtenerVistaRanking(
            @RequestParam(required = false) Long mes,
            @RequestParam(required = false) Long anio,
            @RequestParam(defaultValue = "1") Long page,
            Model model) {

        List<RankingExistenteDto> rankingsExistentes = rankingService.obtenerRankingsExistentes();

        List<DonanteRankingDto> donantes = List.of();
        int totalPages = 1;

        if (rankingsExistentes != null && !rankingsExistentes.isEmpty()) {
            if (anio == null) {
                anio = (long) rankingsExistentes.get(0).anio();
            }
            if (mes == null) {
                mes = (long) rankingsExistentes.get(0).mes();
            }

            donantes = rankingService.obtenerRanking(anio, mes, page);
            totalPages = rankingService.obtenerTotalPaginas(anio, mes);
            totalPages = totalPages == 0 ? 1 : totalPages;
        }

        model.addAttribute("titulo", "Ranking de Donantes");
        model.addAttribute("donante", donantes);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("mes", mes);
        model.addAttribute("anio", anio);
        model.addAttribute("rankingsExistentes", rankingsExistentes);

        return "ranking/ranking";
    }

}

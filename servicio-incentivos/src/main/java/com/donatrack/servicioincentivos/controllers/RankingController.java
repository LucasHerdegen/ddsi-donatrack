package com.donatrack.servicioincentivos.controllers;

import com.donatrack.servicioincentivos.dto.RankingResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ranking")
public class RankingController {

  @GetMapping("/{anio}/{mes}")
  public RankingResponse getRanking(@PathVariable int anio, @PathVariable int mes) {
    // TODO: llamar al service
    return null;
  }
}

package com.donatrack.frontend.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LegalController {

  @GetMapping("/legal")
  public String legal(Model model) {
    model.addAttribute("titulo", "Información legal");
    model.addAttribute("seccionActiva", "legal");

    return "legal";
  }

  @GetMapping("/privacidad")
  public String privacidad(Model model) {
    model.addAttribute("titulo", "Política de privacidad");
    model.addAttribute("seccionActiva", "privacidad");

    return "legal";
  }
}

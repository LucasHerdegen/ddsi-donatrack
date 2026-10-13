package com.donatrack.frontend.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ForbiddenController {

  @GetMapping({"/forbidden", "/403"})
  public String forbidden(Model model) {
    model.addAttribute("titulo", "Acceso denegado");
    return "error/403";
  }
}

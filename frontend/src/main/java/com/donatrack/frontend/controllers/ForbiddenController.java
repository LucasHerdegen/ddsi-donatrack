package com.donatrack.frontend.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseStatus;

@Controller
public class ForbiddenController {

  @GetMapping({"/forbidden", "/403"})
  @ResponseStatus(HttpStatus.FORBIDDEN)
  public String forbidden(Model model) {
    model.addAttribute("titulo", "Acceso denegado");
    return "error/403";
  }
}

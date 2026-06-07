package com.donatrack.serviciologistica.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;

@RestController
@RequestMapping("/api/hello")
public class BasicaController
{
  @GetMapping
  public String hello()
  {
    return "Hola soy pelotudo";
  }

}

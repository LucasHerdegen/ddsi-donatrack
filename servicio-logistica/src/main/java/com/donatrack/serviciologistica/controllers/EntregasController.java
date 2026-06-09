package com.donatrack.serviciologistica.controllers;

import com.donatrack.serviciologistica.services.EntregasService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/entregas")
public class EntregasController
{
  private final EntregasService entregasService;

  @PostMapping("/diarias/{id}")
  public ResponseEntity<?> empezarTraslado(@PathVariable Long id)
  {
    this.entregasService.empezarTraslado(id);

    return ResponseEntity.status(HttpStatus.OK).body("Los estados de las entregas fueron actualizados con exito");
  }
}

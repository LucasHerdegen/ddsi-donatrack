package com.donatrack.serviciologistica.dtos.entregas;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class EntregaConfirmadaDto
{
  @NotEmpty(message = "La lista de fotos es requerida")
  @Size(min = 1, message = "Se requiere al menos una foto confirmar la recepcion de la entrega")
  private final List<String> fotos;

  public EntregaConfirmadaDto(List<String> fotos)
  {
    this.fotos = new ArrayList<>(fotos);
  }

  public List<String> getFotos()
  {
    return Collections.unmodifiableList(this.fotos);
  }
}

package com.donatrack.serviciologistica.dtos.entregas;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class EntregaConfirmadaDto {
  @NotEmpty(message = "Se requiere al menos una foto para confirmar la recepción de la entrega")
  @Size(max = 10, message = "Se permiten como máximo 10 fotos por confirmación")
  private final List<@NotBlank(message = "Cada foto debe contener datos válidos") String> fotos;

  @JsonCreator
  public EntregaConfirmadaDto(@JsonProperty("fotos") List<String> fotos) {
    this.fotos = fotos == null ? new ArrayList<>() : new ArrayList<>(fotos);
  }

  public List<String> getFotos() {
    return Collections.unmodifiableList(this.fotos);
  }
}

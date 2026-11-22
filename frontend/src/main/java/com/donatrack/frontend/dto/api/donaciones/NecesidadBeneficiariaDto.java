package com.donatrack.frontend.dto.api.donaciones;

import com.donatrack.frontend.dto.vistas.SubcategoriDto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;

@JsonIgnoreProperties(ignoreUnknown = true)
public record NecesidadBeneficiariaDto(
    Long id,
    String nombre,
    String descripcion,
    String motivo,
    int cantidadSolicitada,
    int cantidadRecibida,
    boolean esRecurrente,
    boolean esUrgente,
    LocalDate fecha,
    String periodicidad,
    boolean estaCerrada,
    @JsonProperty("subCategoria")
    SubcategoriDto subCategoria) {

  public NecesidadBeneficiariaDto(
      Long id,
      String nombre,
      String descripcion,
      int cantidadSolicitada,
      int cantidadRecibida,
      boolean esRecurrente,
      boolean esUrgente,
      LocalDate fecha) {
    this(
        id,
        nombre,
        descripcion,
        null,
        cantidadSolicitada,
        cantidadRecibida,
        esRecurrente,
        esUrgente,
        fecha,
        null,
        !esRecurrente && cantidadSolicitada > 0 && cantidadRecibida >= cantidadSolicitada,
        null);
  }
}

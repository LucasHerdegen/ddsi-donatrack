package com.donatrack.serviciodonaciones.dtos.entidadesBeneficiarias;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;

import java.time.LocalDate;

@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public record DonacionesAsignadasDto(
    Long id,
    String descripcion,
    String estado,
    LocalDate fechaIngreso,
    int cantidadItems,
    String justificacion
) {
  public DonacionesAsignadasDto(
      Long id,
      String descripcion,
      String estado,
      LocalDate fechaIngreso,
      int cantidadItems) {
    this(id, descripcion, estado, fechaIngreso, cantidadItems, null);
  }
}

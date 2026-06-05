package com.donatrack.servicioincentivos.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDate;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DonacionSDClientDto(
    Long id,
    LocalDate fechaIngreso,
    SubcategoriaRef subcategoria,
    EntidadBeneficiariaRef entidadBeneficiaria,
    int cantidadItems,
    String estado
) {

  @JsonIgnoreProperties(ignoreUnknown = true)
  public record SubcategoriaRef(String nombre, CategoriaRef categoria) {}

  @JsonIgnoreProperties(ignoreUnknown = true)
  public record CategoriaRef(String nombre) {}

  @JsonIgnoreProperties(ignoreUnknown = true)
  public record EntidadBeneficiariaRef(Long id) {}

  public DonacionResponse toDonacionResponse() {
    Long entidadId = entidadBeneficiaria != null ? entidadBeneficiaria.id() : null;
    String categoriaNombre = subcategoria != null && subcategoria.categoria() != null
        ? subcategoria.categoria().nombre()
        : (subcategoria != null ? subcategoria.nombre() : null);
    return new DonacionResponse(id, entidadId, categoriaNombre, estado, fechaIngreso, cantidadItems);
  }
}

package com.donatrack.serviciodonaciones.dtos.necesidades;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NecesidadMaterialRequestDto {

  private Long id;

  private String descripcion;

  private String nombre;

  @NotNull(message = "La subcategoría es obligatoria")
  @JsonAlias({"subCategoria", "sub_categoria"})
  private SubcategoriaRefDto subcategoria;

  @Positive(message = "La cantidad tiene que ser mayor a 0")
  @JsonAlias({"cantidad_solicitada", "cantidadRequerida", "cantidad_requerida"})
  private int cantidadSolicitada;

  @PositiveOrZero(message = "La cantidad recibida no puede ser negativa")
  @JsonAlias({"cantidad_recibida"})
  private int cantidadRecibida;

  @JsonAlias({"es_urgente", "urgente"})
  private boolean esUrgente;

  @JsonAlias({"es_recurrente", "recurrente"})
  private boolean esRecurrente;

  private LocalDate fecha;

  @JsonIgnore
  @AssertTrue(message = "Ingresá una descripción o un nombre para la necesidad")
  public boolean isDescripcionONombrePresente() {
    return tieneTexto(descripcion) || tieneTexto(nombre);
  }

  private static boolean tieneTexto(String valor) {
    return valor != null && !valor.isBlank();
  }
}

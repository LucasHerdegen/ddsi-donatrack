package com.donatrack.serviciodonaciones.dtos.necesidades;

import com.fasterxml.jackson.annotation.JsonAlias;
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

  @JsonAlias({"subCategoria", "sub_categoria"})
  private SubcategoriaRefDto subcategoria;

  @JsonAlias({"cantidad_solicitada", "cantidadRequerida", "cantidad_requerida"})
  private int cantidadSolicitada;

  @JsonAlias({"cantidad_recibida"})
  private int cantidadRecibida;

  @JsonAlias({"es_urgente", "urgente"})
  private boolean esUrgente;

  @JsonAlias({"es_recurrente", "recurrente"})
  private boolean esRecurrente;

  private LocalDate fecha;
}

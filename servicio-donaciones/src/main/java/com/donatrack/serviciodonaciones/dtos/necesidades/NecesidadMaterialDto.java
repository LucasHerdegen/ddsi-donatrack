package com.donatrack.serviciodonaciones.dtos.necesidades;

import com.donatrack.serviciodonaciones.dtos.categorias.SubcategoriaDto;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

import java.time.LocalDate;

@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public record NecesidadMaterialDto(
    Long id,
    String nombre,
    String descripcion,
    SubcategoriaDto subcategoria,
    int cantidadSolicitada,
    int cantidadRecibida,
    boolean esRecurrente,
    boolean esUrgente,
    LocalDate fecha
) {
    @JsonProperty("subCategoria")
    public SubcategoriaDto getSubcategoria() {
        return subcategoria;
    }

    @JsonProperty("fechaCreacion")
    public LocalDate getFechaCreacion() {
        return fecha;
    }
}

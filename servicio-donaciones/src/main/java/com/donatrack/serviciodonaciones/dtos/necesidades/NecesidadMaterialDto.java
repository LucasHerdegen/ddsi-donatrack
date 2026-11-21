package com.donatrack.serviciodonaciones.dtos.necesidades;

import com.donatrack.serviciodonaciones.dtos.categorias.SubcategoriaDto;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import org.springframework.graphql.data.method.annotation.SchemaMapping;

import java.time.LocalDate;

@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public record NecesidadMaterialDto(
    Long id,
    String nombre,
    String descripcion,
    @JsonProperty("subCategoria") SubcategoriaDto subcategoria,
    int cantidadSolicitada,
    int cantidadRecibida,
    boolean esRecurrente,
    boolean esUrgente,
    @JsonProperty("fechaCreacion") LocalDate fecha,
    String periodicidad,
    LocalDate fechaProximoPeriodo
) {

    public NecesidadMaterialDto(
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
        this(id, nombre, descripcion, subcategoria, cantidadSolicitada, cantidadRecibida,
            esRecurrente, esUrgente, fecha, null, null);
    }

    @SchemaMapping(typeName = "NecesidadMaterial", field = "subCategoria")
    public SubcategoriaDto getSubCategoria() {
        return subcategoria;
    }

    @SchemaMapping(typeName = "NecesidadMaterial", field = "fechaCreacion")
    public LocalDate getFechaCreacion() {
        return fecha;
    }
}

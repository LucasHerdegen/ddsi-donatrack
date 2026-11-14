package com.donatrack.frontend.dto.vistas;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDate;

@JsonIgnoreProperties(ignoreUnknown = true)
public record NecesidadDto(
        Long id,
        String nombre,
        String descripcion,
        int cantidadRecibida,
        int cantidadSolicitada,
        boolean esUrgente,
        @JsonAlias("fecha") LocalDate fechaCreacion,
        @JsonAlias("subcategoria") SubcategoriDto subCategoria,
        boolean esRecurrente
) {

}

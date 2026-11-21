package com.donatrack.frontend.dto.api.donaciones;

import com.fasterxml.jackson.annotation.JsonProperty;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@SuppressFBWarnings(value = "EI_EXPOSE_REP2", justification = "DTO para serialización Jackson")
public class NecesidadMaterialRequestDto {

    private String nombre;
    private String descripcion;

    @JsonProperty("subcategoria")
    private SubcategoriaRefDto subcategoria;

    private int cantidadSolicitada;
    private boolean esUrgente;
    private boolean esRecurrente;
    private String periodicidad;
    private LocalDate fecha;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SubcategoriaRefDto {
        private Long id;
        private String nombre;
    }
}

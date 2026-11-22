package com.donatrack.frontend.dto.vistas;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDate;
import java.util.Locale;

@JsonIgnoreProperties(ignoreUnknown = true)
public record NecesidadDto(
        Long id,
        String nombre,
        String descripcion,
        int cantidadRecibida,
        int cantidadSolicitada,
        boolean esUrgente,
        @JsonProperty("fechaCreacion")
        LocalDate fechaCreacion,
        @JsonProperty("subCategoria")
        SubcategoriDto subCategoria,
        boolean esRecurrente,
        String periodicidad,
        LocalDate fechaProximoPeriodo
) {
    public NecesidadDto(
            Long id,
            String nombre,
            String descripcion,
            int cantidadRecibida,
            int cantidadSolicitada,
            boolean esUrgente,
            LocalDate fechaCreacion,
            SubcategoriDto subCategoria,
            boolean esRecurrente
    ) {
        this(id, nombre, descripcion, cantidadRecibida, cantidadSolicitada, esUrgente,
                fechaCreacion, subCategoria, esRecurrente, null, null);
    }

    public String periodicidadLegible() {
        if (!esRecurrente) {
            return null;
        }
        if (periodicidad == null || periodicidad.isBlank()) {
            return "Semanal";
        }
        return switch (periodicidad.toUpperCase(Locale.ROOT)) {
            case "SEMANAL" -> "Semanal";
            case "QUINCENAL" -> "Quincenal";
            case "MENSUAL" -> "Mensual";
            default -> periodicidad;
        };
    }

    public LocalDate proximoPeriodoEfectivo() {
        if (!esRecurrente) {
            return null;
        }
        if (fechaProximoPeriodo != null) {
            return fechaProximoPeriodo;
        }
        LocalDate base = fechaCreacion != null ? fechaCreacion : LocalDate.now();
        String p = periodicidad != null ? periodicidad.toUpperCase(Locale.ROOT) : "SEMANAL";
        return switch (p) {
            case "QUINCENAL" -> base.plusWeeks(2);
            case "MENSUAL" -> base.plusMonths(1);
            default -> base.plusWeeks(1);
        };
    }
}

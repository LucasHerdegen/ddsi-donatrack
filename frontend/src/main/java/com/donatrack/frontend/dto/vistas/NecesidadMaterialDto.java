package com.donatrack.frontend.dto.vistas;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record NecesidadMaterialDto(
        Long id,
        Long entidadBeneficiariaId,
        String nombre,
        String descripcion,
        int cantidadRecibida,
        boolean esUrgente
) {
    public NecesidadMaterialDto(Long id, Long entidadBeneficiariaId, String descripcion, int cantidadRecibida, boolean esUrgente) {
        this(id, entidadBeneficiariaId, null, descripcion, cantidadRecibida, esUrgente);
    }

    public NecesidadMaterialDto(Long id, String descripcion, int cantidadRecibida, boolean esUrgente) {
        this(id, null, null, descripcion, cantidadRecibida, esUrgente);
    }
}


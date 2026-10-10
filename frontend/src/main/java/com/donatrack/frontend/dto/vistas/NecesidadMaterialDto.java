package com.donatrack.frontend.dto.vistas;

public record NecesidadMaterialDto(
        Long id,
        Long entidadBeneficiariaId,
        String descripcion,
        int cantidadRecibida,
        boolean esUrgente
) {
}

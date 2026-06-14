package com.donatrack.serviciodonaciones.dtos.entidadesBeneficiarias;

import jakarta.validation.constraints.NotBlank;

public record EntidadBeneficiariaRequestDto (
        @NotBlank(message = "La razón social es obligatoria")
        String razonSocial,

        @NotBlank(message = "La dirección es obligatoria")
        String direccion
){
}

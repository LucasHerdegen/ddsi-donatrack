package com.donatrack.serviciologistica.dtos.entregas;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EntregaFallidaRequestDto(
    @NotBlank(message = "El motivo de la entrega fallida es obligatorio")
    @Size(max = 500, message = "El motivo no puede superar los 500 caracteres")
    String motivo
) {
}

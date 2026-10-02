package com.donatrack.frontend.forms;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor

public class CamionForm {
    @NotNull(message = "Ingresá el volumen del camión")
    @Positive(message = "El volumen debe ser mayor a 0")
    private Double volumen;

    @NotNull(message = "Ingresá la altura del camión")
    @Positive(message = "La altura debe ser mayor a 0")
    private Double altura;

    @NotNull(message = "Ingresá la capacidad de carga del camión")
    @Positive(message = "La capacidad de carga debe ser mayor a 0")
    private Double capacidadDeCarga;

    @NotBlank(message = "Ingresá la patente del camión")
    private String patente;
}

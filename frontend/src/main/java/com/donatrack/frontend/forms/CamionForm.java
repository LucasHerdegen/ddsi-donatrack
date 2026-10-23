package com.donatrack.frontend.forms;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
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
    private Double capacidadCarga;

    @NotBlank(message = "Ingresá la patente del camión")
    @Pattern(
        regexp = "^([A-Za-z]{3}\\s?[0-9]{3}|[A-Za-z]{2}\\s?[0-9]{3}\\s?[A-Za-z]{2})$",
        message = "La patente debe tener un formato argentino válido (ej. ABC 123 o AB 123 CD)"
    )
    private String patente;
}

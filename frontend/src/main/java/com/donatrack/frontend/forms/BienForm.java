package com.donatrack.frontend.forms;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class BienForm {

    @NotBlank(message = "La descripción del bien es obligatoria")
    private String descripcion;

    private String foto;

    @NotBlank(message = "Debe especificar la magnitud (ej. Kg, Litros, Unidades)")
    private String magnitud;

    @Min(value = 1, message = "La cantidad debe ser mayor a 0")
    private int cantidad;

    @NotBlank(message = "La subcategoría es obligatoria")
    private String subcategoria;

    private boolean perecedero;

    private boolean esNuevo;

    private LocalDate fechaVencimiento;

    public boolean isPerecedero() {
        return this.perecedero || fechaVencimiento != null;
    }
}

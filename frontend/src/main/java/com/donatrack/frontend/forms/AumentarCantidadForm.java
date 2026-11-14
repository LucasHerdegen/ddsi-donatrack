package com.donatrack.frontend.forms;

import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class AumentarCantidadForm {

    @Min(value = 1, message = "La cantidad debe ser al menos 1")
    private int cantidadSolicitada = 1;
}

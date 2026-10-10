package com.donatrack.frontend.forms;

import com.donatrack.frontend.dto.vistas.subcategoriaDto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class NecesidadForm {

    @NotBlank(message = "Ingresá el nombre de la necesidad") private String nombre;
    @NotBlank(message = "Ingresá una descripción")
    private String descripcion;
    private boolean esUrgente;
    @NotBlank(message = "Ingresá la categoria")
    private String nombreCat;
    private boolean esRecurrente;
}

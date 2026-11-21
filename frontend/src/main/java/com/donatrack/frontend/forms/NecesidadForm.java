package com.donatrack.frontend.forms;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class NecesidadForm {

    @NotBlank(message = "Ingresá el nombre de la necesidad") private String nombre;
    @NotBlank(message = "Ingresá una descripción")
    private String descripcion;
    @Min(value = 1, message = "La cantidad debe ser al menos 1")
    private int cantidadSolicitada = 1;
    private boolean esUrgente;
    @NotBlank(message = "Seleccioná una categoría")
    private String categoria;
    @NotBlank(message = "Ingresá la subcategoría")
    private String subcategoria;
    private boolean esRecurrente;
    private String periodicidad = "SEMANAL";
}

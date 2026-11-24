package com.donatrack.frontend.forms;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

@Data
public class NecesidadForm {

  @NotBlank(message = "Ingresá el nombre de la necesidad")
  @Size(max = 120, message = "El nombre no puede superar los 120 caracteres")
  private String nombre;

  @NotBlank(message = "Ingresá una descripción")
  private String descripcion;

  @NotNull(message = "Ingresá la cantidad solicitada")
  @Min(value = 1, message = "La cantidad debe ser mayor a 0")
  private Integer cantidadSolicitada = 1;

  private Long subcategoriaId;

  private String categoria;

  private String subcategoria;

  private String nombreCat;

  private String tipoNecesidad = "EXTRAORDINARIA";

  private String motivo;

  private String periodicidad = "SEMANAL";

  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
  private LocalDate fechaLimite;

  private boolean esUrgente;

  private boolean esRecurrente;

  public boolean esTipoRecurrente() {
    return "RECURRENTE".equalsIgnoreCase(tipoNecesidad) || esRecurrente;
  }
}

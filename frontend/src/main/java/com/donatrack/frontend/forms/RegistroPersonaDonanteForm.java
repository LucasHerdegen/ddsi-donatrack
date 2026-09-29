package com.donatrack.frontend.forms;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class RegistroPersonaDonanteForm {

  @NotBlank(message = "Ingresá tu nombre")
  private String nombre;

  @NotBlank(message = "Ingresá tu apellido")
  private String apellido;

  @NotNull(message = "Ingresá tu fecha de nacimiento")
  @Past(message = "La fecha de nacimiento tiene que ser anterior a hoy")
  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
  private LocalDate fechaNacimiento;

  @NotNull(message = "Ingresá tu número de documento")
  @Positive(message = "El documento tiene que ser un número positivo")
  private Long documento;

  @NotBlank(message = "Elegí una opción")
  private String genero;

  @Valid
  private UbicacionForm ubicacion = new UbicacionForm();
}

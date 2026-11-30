package com.donatrack.frontend.forms;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
@NoArgsConstructor
public class BienForm {

  @NotBlank(message = "La descripción del bien es obligatoria")
  private String descripcion;

  private String foto;

  private MultipartFile fotoArchivo;

  @NotBlank(message = "Debe especificar la magnitud (ej. Kg, Litros, Unidades)")
  @Size(max = 50, message = "La magnitud no puede superar los 50 caracteres")
  private String magnitud;

  @Min(value = 1, message = "La cantidad debe ser mayor a 0")
  private int cantidad = 1;

  @NotBlank(message = "La subcategoría es obligatoria")
  private String subcategoria;

  private boolean perecedero;

  private boolean esNuevo;

  private LocalDate fechaVencimiento;
}

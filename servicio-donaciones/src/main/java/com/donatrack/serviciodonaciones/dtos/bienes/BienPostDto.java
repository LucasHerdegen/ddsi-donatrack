package com.donatrack.serviciodonaciones.dtos.bienes;

import com.donatrack.serviciodonaciones.validations.ValidadorImagenBien;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public class BienPostDto {

  @NotBlank(message = "La descripción del bien es obligatoria")
  private final String descripcion;
  private final String foto;
  @NotBlank(message = "La magnitud es obligatoria")
  @Size(max = 50, message = "La magnitud no puede superar los 50 caracteres")
  private final String magnitud;
  @Positive(message = "La cantidad tiene que ser mayor a 0")
  private final int cantidad;
  @NotBlank(message = "La subcategoría es obligatoria")
  private final String subcategoria;
  private final boolean perecedero;
  private final boolean esNuevo;
  @FutureOrPresent(message = "La fecha de vencimiento no puede ser anterior a hoy")
  private final LocalDate fechaVencimiento;

  @JsonIgnore
  @AssertTrue(message = "Un bien perecedero tiene que tener fecha de vencimiento")
  public boolean isFechaVencimientoPresenteSiPerecedero() {
    return !this.perecedero || this.fechaVencimiento != null;
  }

  @JsonIgnore
  @AssertTrue(message = ValidadorImagenBien.MENSAJE_FOTO_INVALIDA)
  public boolean isFotoValida() {
    return ValidadorImagenBien.esFotoValidaOpcional(this.foto);
  }
}

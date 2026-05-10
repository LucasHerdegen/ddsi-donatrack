package com.donatrack.serviciodonaciones.dtos;

import com.donatrack.serviciodonaciones.domain.donaciones.Bien;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;

@Getter
@RequiredArgsConstructor
public class DonacionEntrantePostDto {
  @Min(value = 0, message = "ID del donante invalido")
  private final int donanteId;

  @NotBlank(message = "La descripcion es requerida")
  private final String descripcion;

  @NotBlank(message = "La lista de bienes es requerida")
  @Size(min = 1, message = "Se requiere al menos un bien para donar")
  private final List<Bien> bienes;
}

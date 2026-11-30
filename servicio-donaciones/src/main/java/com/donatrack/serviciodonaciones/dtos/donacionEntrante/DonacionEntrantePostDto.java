package com.donatrack.serviciodonaciones.dtos.donacionEntrante;

import com.donatrack.serviciodonaciones.dtos.bienes.BienPostDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lombok.Getter;

@Getter
public class DonacionEntrantePostDto
{
  @NotNull(message = "El id del donante es requerido")
  private final Long donanteId;

  @NotBlank(message = "La descripción es requerida")
  private final String descripcion;

  @NotEmpty(message = "La lista de bienes es requerida")
  @Size(min = 1, message = "Se requiere al menos un bien para donar")
  private final List<
      @NotNull(message = "Cada bien de la donación es obligatorio")
      @Valid
      BienPostDto> bienes;

  public DonacionEntrantePostDto(Long donanteId, String descripcion, List<BienPostDto> bienes)
  {
    this.donanteId = donanteId;
    this.descripcion = descripcion;
    this.bienes = bienes != null ? new ArrayList<>(bienes) : null;
  }

  public List<BienPostDto> getBienes()
  {
    return bienes != null ? Collections.unmodifiableList(bienes) : null;
  }
}

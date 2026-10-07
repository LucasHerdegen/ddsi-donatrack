package com.donatrack.serviciodonaciones.dtos.donacionEntrante;

import com.donatrack.serviciodonaciones.dtos.bienes.BienPostDto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
public class DonacionEntrantePostDto
{
  @NotBlank(message = "La descripcion es requerida")
  private final String descripcion;

  @NotEmpty(message = "La lista de bienes es requerida")
  @Size(min = 1, message = "Se requiere al menos un bien para donar")
  private final List<BienPostDto> bienes;

  public DonacionEntrantePostDto(String descripcion, List<BienPostDto> bienes)
  {
    this.descripcion = descripcion;
    this.bienes = bienes != null ? new ArrayList<>(bienes) : null;
  }

  public List<BienPostDto> getBienes()
  {
    return bienes != null ? Collections.unmodifiableList(bienes) : null;
  }
}
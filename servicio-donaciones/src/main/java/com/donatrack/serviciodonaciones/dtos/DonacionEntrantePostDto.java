package com.donatrack.serviciodonaciones.dtos;

import com.donatrack.serviciodonaciones.domain.donaciones.Bien;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
public class DonacionEntrantePostDto
{
  @Min(value = 0, message = "ID del donante invalido")
  private final Long donanteId;

  @NotBlank(message = "La descripcion es requerida")
  private final String descripcion;

  @NotBlank(message = "La lista de bienes es requerida")
  @Size(min = 1, message = "Se requiere al menos un bien para donar")
  private final List<Bien> bienes;

  public DonacionEntrantePostDto(Long donanteId, String descripcion, List<Bien> bienes)
  {
    this.donanteId = donanteId;
    this.descripcion = descripcion;
    this.bienes = bienes != null ? new ArrayList<>(bienes) : null;
  }

  public List<Bien> getBienes()
  {
    return bienes != null ? Collections.unmodifiableList(bienes) : null;
  }
}
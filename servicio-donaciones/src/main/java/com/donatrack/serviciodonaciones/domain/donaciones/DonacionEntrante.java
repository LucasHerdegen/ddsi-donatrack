package com.donatrack.serviciodonaciones.domain.donaciones;

import com.donatrack.serviciodonaciones.domain.donantes.Donante;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
public class DonacionEntrante
{
  private final LocalDate fechaIngreso;
  private final Donante donante;
  private final String descripcion;
  @Getter(AccessLevel.NONE)
  private final List<Bien> bienes;

  @Setter
  private Long id;

  public DonacionEntrante(Donante donante, String descripcion, List<Bien> bienes, Long id)
  {
    this.fechaIngreso = LocalDate.now();
    this.donante = donante;
    this.descripcion = descripcion;
    this.bienes = bienes != null ? new ArrayList<>(bienes) : null;
    this.id = id;
  }

  public DonacionEntrante(Donante donante, String descripcion, List<Bien> bienes)
  {
    this.fechaIngreso = LocalDate.now();
    this.donante = donante;
    this.descripcion = descripcion;
    this.bienes = bienes != null ? new ArrayList<>(bienes) : null;
  }

  public List<Bien> getBienes()
  {
    return bienes != null ? Collections.unmodifiableList(bienes) : null;
  }
}

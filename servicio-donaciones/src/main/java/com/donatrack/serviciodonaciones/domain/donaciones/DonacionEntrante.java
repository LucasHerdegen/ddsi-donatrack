package com.donatrack.serviciodonaciones.domain.donaciones;

import com.donatrack.serviciodonaciones.domain.donantes.Donante;
import lombok.AccessLevel;
import lombok.Getter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
public class DonacionEntrante {
  private final LocalDate fechaIngreso;
  private final Donante donante;
  private final String descripcion;
  @Getter(AccessLevel.NONE)
  private final List<Bien> bienes;

  public DonacionEntrante(Donante donante, String descripcion) {
    this.fechaIngreso = LocalDate.now();
    this.donante = donante;
    this.descripcion = descripcion;
    this.bienes = new ArrayList<>();
  }
}

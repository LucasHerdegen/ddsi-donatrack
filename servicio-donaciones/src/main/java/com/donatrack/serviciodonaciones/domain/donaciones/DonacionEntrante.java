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
  @Getter(AccessLevel.NONE)
  private final Donante donante;
  private final String descripcion;

  @Getter(AccessLevel.NONE)
  private final List<Bien> bienes;

  @Setter
  private Long id;

  @Getter(AccessLevel.NONE)
  private final List<Long> segmentadasIds;

  public DonacionEntrante(Donante donante, String descripcion, List<Bien> bienes, Long id)
  {
    this.fechaIngreso = LocalDate.now();
    this.donante = donante;
    this.descripcion = descripcion;
    this.bienes = bienes != null ? new ArrayList<>(bienes) : null;
    this.id = id;
    this.segmentadasIds = new ArrayList<>();
  }

  public DonacionEntrante(Donante donante, String descripcion, List<Bien> bienes)
  {
    this.fechaIngreso = LocalDate.now();
    this.donante = donante;
    this.descripcion = descripcion;
    this.bienes = bienes != null ? new ArrayList<>(bienes) : null;
    this.segmentadasIds = new ArrayList<>();
  }

  public List<Bien> getBienes()
  {
    return bienes != null ? Collections.unmodifiableList(bienes) : null;
  }

  public List<Long> getSegmentadasIds()
  {
    return segmentadasIds != null ? Collections.unmodifiableList(segmentadasIds) : null;
  }

  public void addSegmentadasIds(List<Long> ids)
  {
    this.segmentadasIds.addAll(ids);
  }

  @edu.umd.cs.findbugs.annotations.SuppressFBWarnings(
      value = "EI_EXPOSE_REP",
      justification = "El donante es una entidad de dominio y su exposición es necesaria."
  )
  public Donante getDonante()
  {
    return donante;
  }
}

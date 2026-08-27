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
  @Setter
  private Long id;

  private final LocalDate fechaIngreso;

  @Getter(AccessLevel.NONE)
  private final Donante donante;

  private final String descripcion;

  @Getter(AccessLevel.NONE)
  private final List<DonacionSegmentada> donacionesSegmentadas;

  public DonacionEntrante(Donante donante, String descripcion, List<DonacionSegmentada> donacionesSegmentadas, Long id)
  {
    this.fechaIngreso = LocalDate.now();
    this.donante = donante;
    this.descripcion = descripcion;
    this.donacionesSegmentadas = donacionesSegmentadas != null ? new ArrayList<>(donacionesSegmentadas) : null;
    this.id = id;
  }

  public DonacionEntrante(Donante donante, String descripcion, List<DonacionSegmentada> donacionesSegmentadas)
  {
    this.fechaIngreso = LocalDate.now();
    this.donante = donante;
    this.descripcion = descripcion;
    this.donacionesSegmentadas = donacionesSegmentadas != null ? new ArrayList<>(donacionesSegmentadas) : null;
  }

  public List<DonacionSegmentada> getDonacionesSegmentadas()
  {
    return donacionesSegmentadas != null ? Collections.unmodifiableList(donacionesSegmentadas) : null;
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

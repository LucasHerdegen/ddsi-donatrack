package com.donatrack.serviciodonaciones.domain.donaciones;

import com.donatrack.serviciodonaciones.domain.donantes.Donante;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@NoArgsConstructor
@Entity
@Table(name = "donacion_entrante")
@Getter
public class DonacionEntrante
{
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Setter
  private Long id;

  @Column(name = "fecha_ingreso")
  private LocalDate fechaIngreso;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "id_donante")
  @Getter(AccessLevel.NONE)
  private Donante donante;

  @Column(name = "descripcion", columnDefinition = "TEXT")
  private String descripcion;

  @OneToMany(cascade = {CascadeType.REMOVE}, fetch = FetchType.EAGER)
  @JoinColumn(name = "id_donacion_entrante")
  @Getter(AccessLevel.NONE)
  private List<DonacionSegmentada> donacionesSegmentadas;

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
      justification = "El donante es una entidad de dominio y su exposiciA3n es necesaria."
  )
  public Donante getDonante()
  {
    return donante;
  }
}

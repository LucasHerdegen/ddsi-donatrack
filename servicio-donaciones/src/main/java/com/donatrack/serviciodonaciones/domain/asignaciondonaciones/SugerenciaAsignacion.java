package com.donatrack.serviciodonaciones.domain.asignaciondonaciones;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import jakarta.persistence.*;

@Setter
@Getter
@Entity
@Table(name = "sugerencia_asignacion")
@lombok.NoArgsConstructor
public class SugerenciaAsignacion
{
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Setter(AccessLevel.NONE)
  @Getter(AccessLevel.NONE)
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "id_donacion_segmentada")
  private DonacionSegmentada donacion;

  @Setter(AccessLevel.NONE)
  @Getter(AccessLevel.NONE)
  @ManyToMany(fetch = FetchType.LAZY)
  @JoinTable(
      name = "sugerencia_entidad",
      joinColumns = @JoinColumn(name = "id_sugerencia"),
      inverseJoinColumns = @JoinColumn(name = "id_entidad_beneficiaria")
  )
  private List<EntidadBeneficiaria> entidadesSugeridas;

  @Column(name = "fecha_generacion")
  private LocalDateTime fechaGeneracion;

  @Enumerated(EnumType.STRING)
  @Column(name = "estado")
  private EstadoSugerencia estado;

  // tengo que hacer esto a mano o sino mvn me llora DIOS

  public void setDonacion(DonacionSegmentada donacion)
  {
    this.donacion = donacion != null ? new DonacionSegmentada(
        donacion.getFechaIngreso(),
        donacion.getBienes(),
        donacion.getSubcategoria()
    ) : null;
  }

  public void setEntidadesSugeridas(List<EntidadBeneficiaria> entidades)
  {
    this.entidadesSugeridas = entidades != null ? new ArrayList<>(entidades) : null;
  }

  public DonacionSegmentada getDonacion()
  {
    return this.donacion != null ? new DonacionSegmentada(
        this.donacion.getFechaIngreso(),
        this.donacion.getBienes(),
        this.donacion.getSubcategoria()
    ) : null;
  }

  public List<EntidadBeneficiaria> getEntidadesSugeridas()
  {
    return Collections.unmodifiableList(entidadesSugeridas);
  }

  public SugerenciaAsignacion(
      DonacionSegmentada donacion,
      LocalDateTime fechaGeneracion,
      EstadoSugerencia estado
  )
  {

    this.donacion = donacion != null ? new DonacionSegmentada(
        donacion.getFechaIngreso(),
        donacion.getBienes(),
        donacion.getSubcategoria()
    ) : null;

    this.entidadesSugeridas = new ArrayList<>();
    this.fechaGeneracion = fechaGeneracion;
    this.estado = estado;
  }
}

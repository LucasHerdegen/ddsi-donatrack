package com.donatrack.serviciodonaciones.domain.asignaciondonaciones;

import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "ranking_necesidad_item")
@Getter
@Setter
@NoArgsConstructor
public class RankingNecesidadItem {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "id_ranking", nullable = false)
  private RankingNecesidades ranking;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "id_necesidad_material", nullable = false)
  private NecesidadMaterial necesidad;

  @Column(name = "posicion", nullable = false)
  private int posicion;

  @Column(name = "puntaje", nullable = false)
  private double puntaje;

  @Column(name = "detalle", length = 255)
  private String detalle;

  @Column(name = "en_consenso", nullable = false)
  private boolean enConsenso;

  public RankingNecesidadItem(
      RankingNecesidades ranking,
      NecesidadMaterial necesidad,
      int posicion,
      double puntaje,
      String detalle,
      boolean enConsenso) {
    this.ranking = ranking;
    this.necesidad = necesidad;
    this.posicion = posicion;
    this.puntaje = puntaje;
    this.detalle = detalle;
    this.enConsenso = enConsenso;
  }
}

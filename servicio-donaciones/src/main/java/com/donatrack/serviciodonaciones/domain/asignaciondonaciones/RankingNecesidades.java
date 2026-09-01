package com.donatrack.serviciodonaciones.domain.asignaciondonaciones;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ranking_necesidades")
@Getter
@Setter
@NoArgsConstructor
public class RankingNecesidades {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "id_donacion_segmentada", nullable = false)
  private DonacionSegmentada donacion;

  @ManyToMany(fetch = FetchType.LAZY)
  @JoinTable(
      name = "necesidad_material_por_ranking",
      joinColumns = @JoinColumn(name = "id_ranking"),
      inverseJoinColumns = @JoinColumn(name = "id_necesidad_material")
  )
  private List<NecesidadMaterial> rankingNecesidades = new ArrayList<>();
}
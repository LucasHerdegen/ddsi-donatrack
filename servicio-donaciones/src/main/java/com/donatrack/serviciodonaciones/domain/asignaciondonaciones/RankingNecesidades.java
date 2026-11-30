package com.donatrack.serviciodonaciones.domain.asignaciondonaciones;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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

  @Enumerated(EnumType.STRING)
  @Column(name = "tipo_algoritmo", length = 50)
  private TipoAlgoritmoAsignacion tipoAlgoritmo;

  @Column(name = "fecha_calculo")
  private LocalDateTime fechaCalculo;

  @Setter(AccessLevel.NONE)
  @Getter(AccessLevel.NONE)
  @OneToMany(
      mappedBy = "ranking",
      cascade = CascadeType.ALL,
      orphanRemoval = true,
      fetch = FetchType.LAZY)
  @OrderBy("posicion ASC")
  private List<RankingNecesidadItem> items = new ArrayList<>();

  public List<RankingNecesidadItem> getItems() {
    return Collections.unmodifiableList(items);
  }

  public void setItems(List<RankingNecesidadItem> nuevosItems) {
    this.items.clear();
    if (nuevosItems != null) {
      for (RankingNecesidadItem item : nuevosItems) {
        if (item != null) {
          item.setRanking(this);
          this.items.add(item);
        }
      }
    }
  }

  public void agregarItem(
      NecesidadMaterial necesidad,
      int posicion,
      double puntaje,
      String detalle,
      boolean enConsenso) {
    RankingNecesidadItem item = new RankingNecesidadItem(
        this,
        necesidad,
        posicion,
        puntaje,
        detalle,
        enConsenso);
    this.items.add(item);
  }

  public List<NecesidadMaterial> getRankingNecesidades() {
    return items.stream()
        .map(RankingNecesidadItem::getNecesidad)
        .toList();
  }

  public void setRankingNecesidades(List<NecesidadMaterial> necesidades) {
    this.items.clear();
    if (necesidades != null) {
      int posicion = 1;
      for (NecesidadMaterial necesidad : necesidades) {
        if (necesidad != null) {
          agregarItem(necesidad, posicion++, 0.0, null, false);
        }
      }
    }
  }
}

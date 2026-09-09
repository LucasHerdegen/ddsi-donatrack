package com.donatrack.servicioincentivos.domain.ranking;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@Table(name = "ranking_item")
@Getter
@NoArgsConstructor
public class RankingItem {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private int posicion;

  @Column(name = "donante_id", nullable = false)
  private Long donanteId; //TODO mapear cuando Donante sea @Entity

  @Column(nullable = false, length = 50)
  private String nombre;

  @Column(name = "misiones_completadas", nullable = false)
  private int misionesCompletadas;

  @Setter
  @Column(name = "es_top3", nullable = false)
  private boolean esTop3;

  @ManyToOne
  @JoinColumn(name = "id_ranking", nullable = false)
  private Ranking ranking;

  public final void setRanking(Ranking ranking) {
    this.ranking = ranking;
  }

  public RankingItem(int posicion, Long donanteId, String nombre, int misionesCompletadas, boolean esTop3) {
    this.posicion = posicion;
    this.donanteId = donanteId;
    this.nombre = nombre;
    this.misionesCompletadas = misionesCompletadas;
    this.esTop3 = esTop3;
  }
}

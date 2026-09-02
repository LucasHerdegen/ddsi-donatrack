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

@Entity
@Table(name = "rankingItem")
@Getter
@NoArgsConstructor
public class RankingItem {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private int posicion;

  @Column(name = "donanteId", nullable = false)
  private Long donanteId; // Donante todavia no es @Entity; queda como columna simple hasta que se mapee

  @Column(nullable = false, length = 50)
  private String nombre;

  @Column(name = "misionesCompletadas", nullable = false)
  private int misionesCompletadas;

  @ManyToOne
  @JoinColumn(name = "idRanking", nullable = false)
  private Ranking ranking;

  public final void setRanking(Ranking ranking) {
    this.ranking = ranking;
  }

  public RankingItem(int posicion, Long donanteId, String nombre, int misionesCompletadas) {
    this.posicion = posicion;
    this.donanteId = donanteId;
    this.nombre = nombre;
    this.misionesCompletadas = misionesCompletadas;
  }
}

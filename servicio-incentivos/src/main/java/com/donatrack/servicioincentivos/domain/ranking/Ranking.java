package com.donatrack.servicioincentivos.domain.ranking;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "ranking", uniqueConstraints = @UniqueConstraint(columnNames = "fecha"))
@Getter
@NoArgsConstructor
public class Ranking {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private LocalDate fecha;

  @Getter(AccessLevel.NONE)
  @OneToMany(mappedBy = "ranking", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<RankingItem> items = new ArrayList<>();

  @SuppressFBWarnings(
      value = "MC_OVERRIDABLE_METHOD_CALL_IN_CONSTRUCTOR",
      justification = "setRanking es requerido para la relacion bidireccional y no puede ser final por Hibernate"
  )
  public Ranking(LocalDate fecha, List<RankingItem> items) {
    this.fecha = fecha;
    this.reemplazarItems(items);
  }

  public List<RankingItem> getItems() {
    return List.copyOf(items);
  }

  public final void reemplazarItems(List<RankingItem> nuevos) {
    this.items.clear();
    nuevos.forEach(item -> {
      item.setRanking(this);
      this.items.add(item);
    });
  }
}

package com.donatrack.servicioincentivos.domain.donacion;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDate;

@Getter
@NoArgsConstructor
@Entity
@Table(name = "donacion")
public class Donacion {
  @Id//con solo id esta bien porque nos llega de otro servicio
  private Long id;
  @Setter
  @Column(name = "donante_id")
  private Long entidadBeneficiariaId;
  @Column(name = "categoria", length = 50)
  private String categoria;
  @Setter
  @Enumerated(value = EnumType.STRING)
  private EstadoDonacion estado;//puede ir como boolean
  @Column(name = "fecha")
  private LocalDate fecha;
  @Column(name = "cantidad_items")
  private int cantidadItems;
  @Setter
  @Column(name = "en_mision_actual", nullable = false)
  private boolean enMisionActual;

  public Donacion(Long id, Long entidadBeneficiariaId, String categoria, EstadoDonacion estado,
      LocalDate fecha, int cantidadItems) {
    this.id = id;
    this.entidadBeneficiariaId = entidadBeneficiariaId;
    this.categoria = categoria;
    this.estado = estado;
    this.fecha = fecha;
    this.cantidadItems = cantidadItems;
    this.enMisionActual = true;
  }
}

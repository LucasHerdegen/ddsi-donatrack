package com.donatrack.servicioincentivos.domain.donacion;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDate;

@Getter
@AllArgsConstructor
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
}

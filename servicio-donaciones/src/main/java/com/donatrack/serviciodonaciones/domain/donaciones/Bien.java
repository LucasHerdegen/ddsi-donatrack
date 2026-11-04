package com.donatrack.serviciodonaciones.domain.donaciones;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "bien")
public class Bien
{
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "descripcion", columnDefinition = "TEXT")
  private String descripcion;

  @Column(name = "foto", columnDefinition = "TEXT")
  private String foto;

  @Column(name = "magnitud", columnDefinition = "VARCHAR(50)")
  private String magnitud;

  @Column(name = "cantidad")
  private int cantidad;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "id_subcategoria")
  private Subcategoria subcategoria;

  @Column(name = "perecedero")
  private boolean perecedero;

  @Column(name = "es_nuevo")
  private boolean esNuevo;

  @Column(name = "fecha_vencimiento")
  private LocalDate fechaVencimiento;

  public boolean esVigente()
  {
    return this.fechaVencimiento == null || !this.fechaVencimiento.isBefore(LocalDate.now());
  }
}

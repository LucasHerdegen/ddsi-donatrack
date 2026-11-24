package com.donatrack.serviciodonaciones.domain.donaciones;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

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

  @Column(name = "foto", columnDefinition = "MEDIUMTEXT")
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

  public void actualizarFoto(String foto)
  {
    this.foto = foto;
  }
}

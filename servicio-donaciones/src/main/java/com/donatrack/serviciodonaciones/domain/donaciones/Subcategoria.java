package com.donatrack.serviciodonaciones.domain.donaciones;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;

@Getter
@lombok.AllArgsConstructor
@NoArgsConstructor(force = true)
@Entity
@Table(name = "subcategoria")
public class Subcategoria
{
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "nombre", columnDefinition = "VARCHAR(50)")
  private String nombre;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "id_categoria")
  private Categoria categoria;

  public Subcategoria(String nombre, Categoria categoria, Long id)
  {
    this.id = id;
    this.nombre = nombre;
    this.categoria = categoria;
  }
}

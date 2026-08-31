package com.donatrack.serviciodonaciones.domain.donaciones;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;

@AllArgsConstructor
@NoArgsConstructor(force = true)
@Entity
@Table(name = "categoria")
@Getter
public class Categoria
{
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "nombre", columnDefinition = "VARCHAR(50)")
  private String nombre;

  public Categoria(String nombre)
  {
    this.nombre = nombre;
  }
}

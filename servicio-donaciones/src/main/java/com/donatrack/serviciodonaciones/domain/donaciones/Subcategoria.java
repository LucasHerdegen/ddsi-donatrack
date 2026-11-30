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
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor(force = true)
@Entity
@Table(name = "subcategoria")
public class Subcategoria {

  private static final String UNIDAD_DEFAULT = "unidades";

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "nombre", columnDefinition = "VARCHAR(50)")
  private String nombre;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "id_categoria")
  private Categoria categoria;

  @Column(name = "unidad_medida", length = 50)
  private String unidadMedida = UNIDAD_DEFAULT;

  public Subcategoria(String nombre, Categoria categoria, Long id) {
    this(id, nombre, categoria, UNIDAD_DEFAULT);
  }

  public Subcategoria(String nombre, Categoria categoria, Long id, String unidadMedida) {
    this(id, nombre, categoria, unidadMedida);
  }

  public String getUnidadMedida() {
    if (unidadMedida == null || unidadMedida.isBlank()) {
      return UNIDAD_DEFAULT;
    }
    return unidadMedida;
  }
}

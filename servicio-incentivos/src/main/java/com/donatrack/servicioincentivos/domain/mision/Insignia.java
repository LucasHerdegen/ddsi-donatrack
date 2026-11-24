package com.donatrack.servicioincentivos.domain.mision;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "insignia")
@Getter
@NoArgsConstructor
public class Insignia {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String nombre;

  @Column(nullable = false, columnDefinition = "TEXT")
  private String descripcion;

  @Column(nullable = false, columnDefinition = "TEXT")
  private String foto;

  @Column
  private LocalDate fecha;

  @Column(name = "url_publicacion", length = 512)
  private String urlPublicacion;

  @Getter(AccessLevel.NONE)
  @OneToOne(mappedBy = "insignia")
  private Mision mision;

  public Mision getMision() {
    return this.mision != null ? new Mision(this.mision) : null;
  }

  public Insignia(Long id, String nombre, String descripcion, String foto, LocalDate fecha) {
    this.id = id;
    this.nombre = nombre;
    this.descripcion = descripcion;
    this.foto = foto;
    this.fecha = fecha;
  }

  public Insignia(Insignia otra, LocalDate fecha) {
    this.id = null;
    this.nombre = otra.getNombre();
    this.descripcion = otra.getDescripcion();
    this.foto = otra.getFoto();
    this.fecha = fecha;
  }
}

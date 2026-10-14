package com.donatrack.servicioincentivos.domain.mision;

import com.donatrack.servicioincentivos.converters.TipoMisionConverter;
import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.donante.CategoriaDonante;
import com.donatrack.servicioincentivos.domain.donante.Donante;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "mision")
public class Mision {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, length = 50)
  private String nombre;

  @Column(nullable = false, length = 255)
  private String descripcion;

  @OneToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "id_insignia", nullable = false, unique = true)
  private Insignia insignia;

  @Column(name = "cantidad_total", nullable = false)
  private int cantidadTotal;

  //se persiste con TipoMisionConverter, no es herencia (interfaz stateless)
  @Convert(converter = TipoMisionConverter.class)
  @Column(name = "tipo_mision", nullable = false, length = 30)
  private TipoMision tipoMision;

  @Column(name = "sig_mision")
  private Long sigMisionId;

  @ManyToOne
  @JoinColumn(name = "id_categoria_donante")
  private CategoriaDonante categoriaDonante;

  protected Mision() { }

  public Mision(Long id, String nombre, String descripcion, Insignia insignia, int cantidadTotal,
      TipoMision tipoMision, Long sigMisionId) {
    this.id = id;
    this.nombre = nombre;
    this.descripcion = descripcion;
    this.insignia = insignia;
    this.cantidadTotal = cantidadTotal;
    this.tipoMision = tipoMision;
    this.sigMisionId = sigMisionId;
  }

  public Mision(Long id, String nombre, String descripcion, Insignia insignia, int cantidadTotal,
      TipoMision tipoMision, Long sigMisionId, CategoriaDonante categoriaDonante) {
    this.id = id;
    this.nombre = nombre;
    this.descripcion = descripcion;
    this.insignia = insignia;
    this.cantidadTotal = cantidadTotal;
    this.tipoMision = tipoMision;
    this.sigMisionId = sigMisionId;
    this.categoriaDonante = (categoriaDonante != null) ? new CategoriaDonante(categoriaDonante) : null;
  }

  public boolean estaCompletada(Donante donante, Donacion donacion){
    return tipoMision.estaCompletada(donante,donacion, cantidadTotal);
  }
  public int estadoActual(Donante donante){
    return tipoMision.estadoActual(donante);
  }

  //copia mision
  public Mision(Mision otraMision) {
    this.id = otraMision.id;
    this.nombre = otraMision.nombre;
    this.descripcion = otraMision.descripcion;
    this.insignia = otraMision.insignia;
    this.cantidadTotal = otraMision.cantidadTotal;
    this.tipoMision = otraMision.tipoMision;
    this.sigMisionId = otraMision.sigMisionId;
    this.categoriaDonante = (otraMision.categoriaDonante != null) ? new CategoriaDonante(otraMision.categoriaDonante) : null;
  }
  public CategoriaDonante getCategoriaDonante() {
    return (this.categoriaDonante != null) ? new CategoriaDonante(this.categoriaDonante) : null;
  }

  public void setCategoriaDonante(CategoriaDonante categoriaDonante) {
    this.categoriaDonante = (categoriaDonante != null) ? new CategoriaDonante(categoriaDonante) : null;
  }

}

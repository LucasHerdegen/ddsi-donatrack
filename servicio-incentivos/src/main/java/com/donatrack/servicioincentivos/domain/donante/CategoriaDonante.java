package com.donatrack.servicioincentivos.domain.donante;


import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.mision.Insignia;
import com.donatrack.servicioincentivos.domain.mision.Mision;
import java.time.LocalDate;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@NoArgsConstructor
@Entity
@Getter
@Table(name = "categoria_donante")
public class CategoriaDonante {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id_categoria")
  private long idCat;
  @Column(name = "nombre", length = 50)
  private String nombre;

  @Transient
  private Mision misionActual;
  //misiona ctual la sabesmos por la ultima isignea del doante

  //valor nulleable en caso de ser la ultima cat
  public CategoriaDonante(String nombre, Mision mision, long idCat) {
    this.nombre = nombre;
    this.misionActual = new Mision(mision);
    this.idCat=idCat;

  }
  public Mision getMisionActual() {

    if (this.misionActual == null) {
      return null;
    }
    //copia
    return new Mision(this.misionActual);
  }
  public Mision nuevaDonacion(Donante donante, Donacion donacion) {
    if(misionActual != null && misionActual.estaCompletada(donante, donacion)){
      return new Mision(misionActual);
    }
    return null;
  }
  //todo verificar que hacee eta funcion
  public void asignarInsignia(Donante donante, Mision mision) {
    donante.setInicioRacha(null); ;
    donante.agregarInsignia(new Insignia(mision.getInsignia(), LocalDate.now()));
  }

  public void setMisionActual(Mision misionActual) {
    this.misionActual = (misionActual != null) ? new Mision(misionActual) : null;
  }

  public void cambiarCategoria(String nuevaCat) {
    nombre = nuevaCat;
  }
  public void actualizarMisionActual(Mision nuevaMision) {
    if (nuevaMision != null) {
      this.misionActual = new Mision(nuevaMision);
    } else {
      this.misionActual = null;
    }
  }

  public CategoriaDonante(CategoriaDonante otra) {
    this.idCat = otra.idCat;
    this.nombre = otra.nombre;
    this.misionActual = (otra.misionActual != null) ? new Mision(otra.misionActual) : null;
  }

}

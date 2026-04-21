package com.donatrack.serviciodonaciones.domain.donantes;

import com.donatrack.serviciodonaciones.domain.contacto.Contacto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PersonaDonante implements Donante {
  // Crespo: Esto lo agregue para poder construir a Personas donantes de forma parcial
  public PersonaDonante(String nombre, int documento) {
    this.nombre = nombre;
    this.documento = documento;
    this.contacto = new Contacto();
  }

  @Override
  public void notificar() {
    // [TODO]
  }

  private String nombre;
  private String apellido;
  private int edad;
  private int documento;
  private String genero;
  private String direccion;
  private Contacto contacto;
}

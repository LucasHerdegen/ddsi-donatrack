package com.donatrack.serviciodonaciones.domain.donantes;

import com.donatrack.serviciodonaciones.domain.contacto.Contacto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DonanteJuridico implements Donante {
  // Crespo: Esto lo agregue para poder construir a Personas donantes de forma parcial
  public DonanteJuridico(String razonSocial) {
    this.razonSocial = razonSocial;
    this.contacto = new Contacto();
  }

  @Override
  public void notificar() {
    // [TODO]
  }

  private String razonSocial;
  private String direccion;
  private String telefono;
  private Contacto contacto;
}

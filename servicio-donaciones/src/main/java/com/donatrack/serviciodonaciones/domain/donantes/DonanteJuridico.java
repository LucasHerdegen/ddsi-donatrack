package com.donatrack.serviciodonaciones.domain.donantes;

import com.donatrack.serviciodonaciones.domain.contacto.Contacto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DonanteJuridico implements Donante {
  @Override
  public void notificar() {
    // [TODO]
  }

  private String razonSocial;
  private String direccion;
  private String telefono;
  private Contacto contacto;
}

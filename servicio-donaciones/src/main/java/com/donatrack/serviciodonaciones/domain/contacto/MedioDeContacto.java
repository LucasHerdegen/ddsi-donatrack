package com.donatrack.serviciodonaciones.domain.contacto;

import lombok.Getter;

@Getter
public class MedioDeContacto {
  private String medio;
  private TipoContacto tipo;
  private boolean predeterminado;

  public MedioDeContacto(String medio, TipoContacto tipo) {
    this.medio = medio;
    this.tipo = tipo;
    this.predeterminado = false;
  }

  public MedioDeContacto(String medio, TipoContacto tipo, boolean predeterminado) {
    this.medio = medio;
    this.tipo = tipo;
    this.predeterminado = predeterminado;
  }
}

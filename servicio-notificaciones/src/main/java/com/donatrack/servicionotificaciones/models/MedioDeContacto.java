package com.donatrack.servicionotificaciones.models;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MedioDeContacto {
  public MedioDeContacto(String medio, TipoContacto tipo) {
    this.medio = medio;
    this.tipo = tipo;
  }

  private String medio;
  private TipoContacto tipo;
}

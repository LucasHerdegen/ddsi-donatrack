package com.donatrack.serviciodonaciones.domain.contacto;

import java.util.ArrayList;
import java.util.List;

public class Contacto {
  private List<MedioDeContacto> contactos;

  public Contacto() {
    this.contactos = new ArrayList<MedioDeContacto>();
  }

  public void agregarMedioDeContacto(MedioDeContacto contacto) {
    this.contactos.add(contacto);
  }

  public boolean eliminarMedioDeContacto(MedioDeContacto contacto) {
    return this.contactos.remove(contacto);
  }

  public MedioDeContacto obtenerMedioPrincipal(MedioDeContacto contacto) {
    List<MedioDeContacto> medioPredeterminado = new ArrayList<>();
    for (MedioDeContacto medioDeContacto : this.contactos) {
      if (medioDeContacto.isPredeterminado()) {
        medioPredeterminado.add(medioDeContacto);
      }
    }

    if (medioPredeterminado.isEmpty()) {
      throw new RuntimeException("No se encontró ningún contacto predeterminado");
    }
    if (medioPredeterminado.size() > 1) {
      throw new RuntimeException("Se encontrarón dos o mas contactos predeterminados");
    }

    return medioPredeterminado.getFirst();
  }
}

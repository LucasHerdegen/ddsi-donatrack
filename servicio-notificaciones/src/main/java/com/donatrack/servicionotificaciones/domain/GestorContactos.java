package com.donatrack.servicionotificaciones.domain;

import java.util.ArrayList;
import java.util.List;

public class GestorContactos {

  private final List<MedioDeContacto> medios;

  public GestorContactos() {
    this.medios = new ArrayList<>();
  }

  public void agregarMedioDeContacto(MedioDeContacto medio) {
    if (medio != null) {
      this.medios.add(medio);
    }
  }

  public boolean eliminarMedioDeContacto(MedioDeContacto contacto) {
    return this.medios.remove(contacto);
  }

  public MedioDeContacto obtenerMedioPrincipal() {
    List<MedioDeContacto> medioPredeterminado = new ArrayList<>();

    for (MedioDeContacto medioDeContacto : this.medios) {
      if (medioDeContacto.isPredeterminado()) {
        medioPredeterminado.add(medioDeContacto);
      }
    }

    if (medioPredeterminado.size() > 1) {
      throw new RuntimeException("Se encontraron dos o más contactos predeterminados");
    }

    if (medioPredeterminado.isEmpty()) {
      return this.medios.isEmpty() ? null : this.medios.getFirst();
    }

    return medioPredeterminado.getFirst();
  }

  public List<MedioDeContacto> obtenerContactos() {
    return new ArrayList<>(this.medios);
  }
}

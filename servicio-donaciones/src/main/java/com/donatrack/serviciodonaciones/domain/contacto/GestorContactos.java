package com.donatrack.serviciodonaciones.domain.contacto;

import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GestorContactos
{
  private final List<MedioDeContacto> contactos;

  public GestorContactos()
  {
    this.contactos = new ArrayList<MedioDeContacto>();
  }

  public List<MedioDeContacto> getContactos()
  {
    return Collections.unmodifiableList(this.contactos);
  }

  public void agregarMedioDeContacto(MedioDeContacto contacto)
  {
    this.contactos.add(contacto);
  }

  public boolean eliminarMedioDeContacto(MedioDeContacto contacto)
  {
    return this.contactos.remove(contacto);
  }

  public MedioDeContacto obtenerMedioPrincipal()
  {
    List<MedioDeContacto> medioPredeterminado = new ArrayList<>();
    for (MedioDeContacto medioDeContacto : this.contactos)
    {
      if (medioDeContacto.isPredeterminado())
      {
        medioPredeterminado.add(medioDeContacto);
      }
    }

    if (medioPredeterminado.isEmpty())
    {
      throw new RuntimeException("No se encontró ningún contacto predeterminado");
    }
    if (medioPredeterminado.size() > 1)
    {
      throw new RuntimeException("Se encontrarón dos o mas contactos predeterminados");
    }

    return medioPredeterminado.getFirst();
  }
}

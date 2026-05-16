package com.donatrack.serviciodonaciones.domain.donantes;

import com.donatrack.serviciodonaciones.domain.contacto.GestorContactos;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Persona implements Donante
{
  private Long id;
  private String nombre;
  private String apellido;
  private int edad;
  private int documento;
  private String genero;
  private String direccion;
  private GestorContactos contacto;

  // Crespo: Esto lo agregue para poder construir a Personas donantes de forma parcial
  public Persona(String nombre, int documento)
  {
    this.nombre = nombre;
    this.documento = documento;
    this.contacto = new GestorContactos();
  }

  public Persona(String nombre, int documento, Long id)
  {
    this.nombre = nombre;
    this.documento = documento;
    this.contacto = new GestorContactos();
    this.id = id;
  }

  @Override
  public void notificar()
  {
    // TODO
  }


}

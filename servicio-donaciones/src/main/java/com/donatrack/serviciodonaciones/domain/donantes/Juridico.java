package com.donatrack.serviciodonaciones.domain.donantes;

import com.donatrack.serviciodonaciones.domain.contacto.GestorContactos;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Juridico implements Donante
{
  private Long id;
  private String razonSocial;
  private TipoOrganizacion tipoOrganizacion;
  private String rubro;
  private GestorContactos contacto;

  // Crespo: Esto lo agregue para poder construir a Personas donantes de forma parcial
  public Juridico(String razonSocial)
  {
    this.razonSocial = razonSocial;
    this.contacto = new GestorContactos();
  }

  public Juridico(String razonSocial, Long id)
  {
    this.razonSocial = razonSocial;
    this.contacto = new GestorContactos();
    this.id = id;
  }

  @Override
  public void notificar()
  {
    // [TODO]
  }


}

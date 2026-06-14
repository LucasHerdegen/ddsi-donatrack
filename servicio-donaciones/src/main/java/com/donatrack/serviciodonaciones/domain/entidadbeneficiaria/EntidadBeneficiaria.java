package com.donatrack.serviciodonaciones.domain.entidadbeneficiaria;

import com.donatrack.serviciodonaciones.domain.contacto.GestorContactos;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

@Getter
@Setter
public class EntidadBeneficiaria
{
  private Long id;
  private String razonSocial;
  private String direccion;
  private GestorContactos contacto;
  @Setter(AccessLevel.NONE)
  @Getter(AccessLevel.NONE)
  private List<NecesidadMaterial> necesidades;

  public List<NecesidadMaterial> getNecesidades()
  {
    return necesidades != null ? Collections.unmodifiableList(necesidades) : null;
  }

  public void setNecesidades(List<NecesidadMaterial> necesidades)
  {
    this.necesidades = necesidades != null ? new ArrayList<>(necesidades) : null;
  }

  public EntidadBeneficiaria(String razonSocial, String direccion, GestorContactos contacto)
  {
    this.razonSocial = razonSocial;
    this.direccion = direccion;
    this.contacto = contacto;
  }
}
package com.donatrack.serviciodonaciones.domain.entidadbeneficiaria;

import com.donatrack.serviciodonaciones.domain.donantes.Ubicacion;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class EntidadBeneficiaria
{
  private Long id;

  private String razonSocial;

  private Ubicacion ubicacion;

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

  public EntidadBeneficiaria(String razonSocial, Ubicacion ubicacion)
  {
    this.razonSocial = razonSocial;
    this.ubicacion = ubicacion;
  }
}
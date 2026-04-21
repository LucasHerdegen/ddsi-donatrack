package com.donatrack.serviciodonaciones.domain.entidadbeneficiaria;

import com.donatrack.serviciodonaciones.domain.contacto.Contacto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EntidadBeneficiaria {
  private String razonSocial;
  private String direccion;
  private String telefono;
  private Contacto contacto;
}
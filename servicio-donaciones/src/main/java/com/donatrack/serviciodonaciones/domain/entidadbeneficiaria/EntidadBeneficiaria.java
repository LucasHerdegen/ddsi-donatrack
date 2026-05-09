package com.donatrack.serviciodonaciones.domain.entidadbeneficiaria;

import com.donatrack.serviciodonaciones.domain.contacto.GestorContactos;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EntidadBeneficiaria {
  private String razonSocial;
  private String direccion;
  private GestorContactos contacto;
}
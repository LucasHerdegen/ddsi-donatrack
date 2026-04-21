package com.donatrack.serviciodonaciones.domain.entidadBeneficiaria;

import com.donatrack.serviciodonaciones.domain.contacto.Contacto;
import lombok.Data;

@Data
public class EntidadBeneficiaria {
  private String razonSocial;
  private String direccion;
  private String telefono;
  private Contacto contacto; // TODO Crespo
}
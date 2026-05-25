package com.donatrack.serviciodonaciones.dtos.donantes;

import com.donatrack.serviciodonaciones.domain.donantes.TipoOrganizacion;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DonantePostDto
{
  private TipoDonante tipoDonante;

  // juridico
  private String razonSocial;
  private TipoOrganizacion tipoOrganizacion;
  private String rubro;

  // persona
  private String nombre;
  private String apellido;
  private Integer edad;
  private Integer documento;
  private String genero;
  private String direccion;
}

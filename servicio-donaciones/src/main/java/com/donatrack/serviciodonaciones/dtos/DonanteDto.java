package com.donatrack.serviciodonaciones.dtos;

import com.donatrack.serviciodonaciones.domain.contacto.MedioDeContacto;
import com.donatrack.serviciodonaciones.domain.donantes.TipoOrganizacion;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;
import lombok.Singular;

import java.util.Collections;
import java.util.List;

@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DonanteDto
{
  private Long id;
  private String tipo; // "PERSONA" o "JURIDICO"

  // Datos de Persona
  private String nombre;
  private String apellido;
  private Integer documento;

  // Datos de Juridico
  private String razonSocial;
  private TipoOrganizacion tipoOrganizacion;

  @Singular
  private List<MedioDeContactoDto> contactos;

  public List<MedioDeContactoDto> getContactos()
  {
    return Collections.unmodifiableList(this.contactos);
  }
}

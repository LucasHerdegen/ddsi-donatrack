package com.donatrack.serviciodonaciones.mappers;

import com.donatrack.serviciodonaciones.domain.contacto.MedioDeContacto;
import com.donatrack.serviciodonaciones.domain.donantes.Donante;
import com.donatrack.serviciodonaciones.domain.donantes.Juridico;
import com.donatrack.serviciodonaciones.domain.donantes.Persona;
import com.donatrack.serviciodonaciones.dtos.donantes.DonanteDto;
import com.donatrack.serviciodonaciones.dtos.donantes.MedioDeContactoDto;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class DonanteMapper
{

  public DonanteDto donanteToDonanteDto(Donante donante)
  {
    DonanteDto.DonanteDtoBuilder builder = DonanteDto.builder().id(donante.getId());

    if (donante instanceof Persona p)
    {
      builder.tipo("PERSONA")
          .nombre(p.getNombre())
          .apellido(p.getApellido())
          .documento(p.getDocumento())
          .contactos(mapContactos(p.getContacto().getContactos()));
    } else if (donante instanceof Juridico j)
    {
      builder.tipo("JURIDICO")
          .razonSocial(j.getRazonSocial())
          .tipoOrganizacion(j.getTipoOrganizacion())
          .contactos(mapContactos(j.getContacto().getContactos()));
    }

    return builder.build();
  }

  private List<MedioDeContactoDto> mapContactos(List<MedioDeContacto> contactos)
  {
    if (contactos == null) return Collections.emptyList();
    return contactos.stream()
        .map(c -> new MedioDeContactoDto(c.getMedio(), c.getTipo(), c.isPredeterminado()))
        .collect(Collectors.toList());
  }
}

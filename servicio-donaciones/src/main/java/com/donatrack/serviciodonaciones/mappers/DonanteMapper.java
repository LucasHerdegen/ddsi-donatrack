package com.donatrack.serviciodonaciones.mappers;

import com.donatrack.serviciodonaciones.domain.contacto.MedioDeContacto;
import com.donatrack.serviciodonaciones.domain.donantes.Donante;
import com.donatrack.serviciodonaciones.domain.donantes.Juridico;
import com.donatrack.serviciodonaciones.domain.donantes.Persona;
import com.donatrack.serviciodonaciones.domain.donantes.TipoOrganizacion;
import com.donatrack.serviciodonaciones.dtos.donantes.DonanteDto;
import com.donatrack.serviciodonaciones.dtos.donantes.DonantePostDto;
import com.donatrack.serviciodonaciones.dtos.donantes.MedioDeContactoDto;
import com.donatrack.serviciodonaciones.dtos.donantes.TipoDonante;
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
  
  public Donante donantePostDtoToDonante(DonantePostDto dto)
  {
    if (dto.getTipoDonante() == TipoDonante.PERSONA)
    {
      Persona persona = new Persona(dto.getNombre(), dto.getDocumento() != null ? dto.getDocumento() : 0);
      persona.setApellido(dto.getApellido());
      persona.setEdad(dto.getEdad() != null ? dto.getEdad() : 0);
      persona.setGenero(dto.getGenero());
      persona.setDireccion(dto.getDireccion());
      return persona;
    } else if (dto.getTipoDonante() == TipoDonante.JURIDICO)
    {
      Juridico juridico = new Juridico(dto.getRazonSocial());
      juridico.setTipoOrganizacion(dto.getTipoOrganizacion());
      juridico.setRubro(dto.getRubro());
      return juridico;
    }
    return null;
  }

  private List<MedioDeContactoDto> mapContactos(List<MedioDeContacto> contactos)
  {
    if (contactos == null) return Collections.emptyList();
    return contactos.stream()
        .map(c -> new MedioDeContactoDto(c.getMedio(), c.getTipo(), c.isPredeterminado()))
        .collect(Collectors.toList());
  }
}

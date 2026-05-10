package com.donatrack.serviciodonaciones.services.implem;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionEntrante;
import com.donatrack.serviciodonaciones.domain.donantes.Persona;
import com.donatrack.serviciodonaciones.dtos.DonacionEntranteDto;
import com.donatrack.serviciodonaciones.dtos.DonacionEntrantePostDto;
import com.donatrack.serviciodonaciones.dtos.DonanteDto;
import com.donatrack.serviciodonaciones.services.DonacionService;
import org.springframework.stereotype.Service;

@Service
public class DonacionServiceImplem implements DonacionService {

  @Override
  public DonacionEntranteDto createDonacion(DonacionEntrantePostDto dto) {
    var donante = new Persona("Lucardo", 1242342); // TODO: CAMBIARLO POR UNA LLAMADA AL DonanteRepository

    if (donante == null)
      return null;

    var donacionEntrante = new DonacionEntrante(donante, dto.getDescripcion(), dto.getBienes());

    // TODO: Guardarlo en DonacionRepository [ repository.save(donacionEntrante) ]

    var donanteDto = new DonanteDto();

    return new DonacionEntranteDto(
        donacionEntrante.getFechaIngreso(), donanteDto, donacionEntrante.getDescripcion(), donacionEntrante.getBienes()
    );
  }
}

package com.donatrack.serviciodonaciones.services.implem;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionEntrante;
import com.donatrack.serviciodonaciones.domain.donaciones.FactoryDonacion;
import com.donatrack.serviciodonaciones.dtos.DonacionEntranteDto;
import com.donatrack.serviciodonaciones.dtos.DonacionEntrantePostDto;
import com.donatrack.serviciodonaciones.dtos.DonanteDto;
import com.donatrack.serviciodonaciones.repositories.DonacionRepository;
import com.donatrack.serviciodonaciones.repositories.DonanteRepository;
import com.donatrack.serviciodonaciones.services.DonacionService;
import org.springframework.stereotype.Service;

@Service
public class DonacionServiceImplem implements DonacionService
{
  private final DonacionRepository donacionRepository;
  private final DonanteRepository donanteRepository;
  private final FactoryDonacion factoryDonacion = new FactoryDonacion();

  public DonacionServiceImplem(DonacionRepository donacionRepository, DonanteRepository donanteRepository)
  {
    this.donacionRepository = donacionRepository;
    this.donanteRepository = donanteRepository;
  }

  @Override
  public DonacionEntranteDto createDonacion(DonacionEntrantePostDto dto)
  {
    var donante = donanteRepository.getDonante(dto.getDonanteId());

    if (donante == null)
      return null;

    var donacionEntrante = new DonacionEntrante(donante, dto.getDescripcion(), dto.getBienes());

    var nuevaDonacion = donacionRepository.createDonacion(donacionEntrante);

    var donacionesSegmentadas = this.factoryDonacion.crearDonacionesSegmentadas(
        nuevaDonacion.getBienes(), nuevaDonacion.getDonante(), nuevaDonacion.getDescripcion()
    );

    donacionRepository.createDonacionSegmentada(donacionesSegmentadas);

    var donanteDto = new DonanteDto(donante.getId());

    return new DonacionEntranteDto(
        nuevaDonacion.getId(),
        nuevaDonacion.getFechaIngreso(),
        donanteDto,
        nuevaDonacion.getDescripcion(),
        nuevaDonacion.getBienes()
    );
  }
}

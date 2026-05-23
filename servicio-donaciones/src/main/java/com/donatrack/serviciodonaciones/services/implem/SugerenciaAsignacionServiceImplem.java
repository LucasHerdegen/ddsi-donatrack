package com.donatrack.serviciodonaciones.services.implem;


import com.donatrack.serviciodonaciones.dtos.asignacionDonaciones.SugerenciaAsignacionDto;
import com.donatrack.serviciodonaciones.dtos.entidadesBeneficiarias.EntidadBeneficiariaDto;
import com.donatrack.serviciodonaciones.exceptions.SugerenciaNullException;
import com.donatrack.serviciodonaciones.mappers.DonacionSegmentadaMapper;
import com.donatrack.serviciodonaciones.mappers.EntidadBeneficiariaMapper;
import com.donatrack.serviciodonaciones.mappers.SugerenciaAsignacionMapper;
import com.donatrack.serviciodonaciones.repositories.implem.DonacionRepositoryImplem;
import com.donatrack.serviciodonaciones.repositories.implem.SugerenciaRepositoryImplem;
import com.donatrack.serviciodonaciones.services.SugerenciaAsignacionService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class SugerenciaAsignacionServiceImplem implements SugerenciaAsignacionService {
  private final DonacionSegmentadaMapper donacionSegmentadaMapper;
  private final EntidadBeneficiariaMapper entidadBeneficiariaMapper;
  private final SugerenciaAsignacionMapper sugerenciaAsignacionMapper;
  private SugerenciaRepositoryImplem sugerenciaRepository;

  public SugerenciaAsignacionServiceImplem(SugerenciaRepositoryImplem sugerenciaRepository, DonacionSegmentadaMapper donacionSegmentadaMapper, EntidadBeneficiariaMapper entidadBeneficiariaMapper, SugerenciaAsignacionMapper sugerenciaAsignacionMapper, DonacionRepositoryImplem donacionRepositoryImplem) {
    this.sugerenciaRepository = sugerenciaRepository;
    this.donacionSegmentadaMapper = donacionSegmentadaMapper;
    this.entidadBeneficiariaMapper = entidadBeneficiariaMapper;
    this.sugerenciaAsignacionMapper = sugerenciaAsignacionMapper;
  }

  @Override
  public SugerenciaAsignacionDto getSugerencia(Long id)
  {
    var sugerencia = this.sugerenciaRepository.getSugerencia(id);

    if(sugerencia == null)
      throw new SugerenciaNullException("Sugerencia was not found");

    var donacionDto = donacionSegmentadaMapper.donacionSegmentadaToDonacionSegmentadaDto(sugerencia.getDonacion());
    var entidadesDto = new ArrayList<EntidadBeneficiariaDto>();

    for (int i = 0; i < sugerencia.getEntidadesSugeridas().size(); i++)
    {
      entidadesDto.add(entidadBeneficiariaMapper.entidadToEntidadDto(sugerencia.getEntidadesSugeridas().get(i)));
    }

    return this.sugerenciaAsignacionMapper.sugerenciaToSugerenciaDto(sugerencia, donacionDto, entidadesDto);
  }
}

package com.donatrack.serviciodonaciones.services.implem;

import com.donatrack.serviciodonaciones.dtos.donantes.DonanteDto;
import com.donatrack.serviciodonaciones.dtos.donantes.DonantePostDto;
import com.donatrack.serviciodonaciones.exceptions.DonanteNullException;
import com.donatrack.serviciodonaciones.mappers.DonanteMapper;
import com.donatrack.serviciodonaciones.repositories.DonanteRepository;
import com.donatrack.serviciodonaciones.security.JwtUserDto;
import com.donatrack.serviciodonaciones.services.DonanteService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DonanteServiceImplem implements DonanteService
{
  private final DonanteRepository donanteRepository;
  private final DonanteMapper donanteMapper;

  public DonanteServiceImplem(DonanteRepository donanteRepository, DonanteMapper donanteMapper)
  {
    this.donanteRepository = donanteRepository;
    this.donanteMapper = donanteMapper;
  }

  @Override
  public List<DonanteDto> getDonantes()
  {
    return this.donanteRepository.findAll().stream()
        .map(this.donanteMapper::donanteToDonanteDto)
        .collect(Collectors.toList());
  }

  @Override
  public DonanteDto getDonante(Long id)
  {
    var donante = this.donanteRepository.findById(id).orElse(null);

    if (donante == null)
      throw new DonanteNullException("The donante was not found");

    return this.donanteMapper.donanteToDonanteDto(donante);
  }

  @Override
  public DonanteDto createDonante(JwtUserDto user, DonantePostDto donantePostDto)
  {
    var donante = this.donanteMapper.donantePostDtoToDonante(user.getId(), donantePostDto);
    var savedDonante = this.donanteRepository.save(donante);

    return this.donanteMapper.donanteToDonanteDto(savedDonante);
  }

  @Override
  public DonanteDto updateDonante(Long id, DonantePostDto donantePostDto)
  {
    var existingDonante = this.donanteRepository.findById(id).orElse(null);

    if (existingDonante == null)
      throw new DonanteNullException("The donante was not found");

    var donante = this.donanteMapper.donantePostDtoToDonante(id, donantePostDto);
    var updatedDonante = this.donanteRepository.save(donante);
    return this.donanteMapper.donanteToDonanteDto(updatedDonante);
  }

  @Override
  public void deleteDonante(Long id)
  {
    this.donanteRepository.deleteById(id);
  }
}

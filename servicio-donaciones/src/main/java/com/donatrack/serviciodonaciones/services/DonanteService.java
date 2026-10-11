package com.donatrack.serviciodonaciones.services;

import com.donatrack.serviciodonaciones.dtos.donantes.DonanteDto;
import com.donatrack.serviciodonaciones.dtos.donantes.DonantePostDto;
import com.donatrack.serviciodonaciones.dtos.donantes.DonanteQuery;
import com.donatrack.serviciodonaciones.events.UsuarioRegistradoEvent;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface DonanteService
{
  DonanteDto getDonante(Long id);

  List<DonanteDto> getDonantes();

  Page<DonanteDto> getDonantes(DonanteQuery query);

  DonanteDto createDonante(Long id, DonantePostDto donantePostDto);

  DonanteDto updateDonante(Long id, DonantePostDto donantePostDto);

  void deleteDonante(Long id);

  void importarDonantesCsv(MultipartFile file);

  void finalizarCreacionDonante(UsuarioRegistradoEvent event);
}

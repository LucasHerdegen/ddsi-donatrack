package com.donatrack.frontend.services;

import com.donatrack.frontend.dto.api.donaciones.DonanteQuery;
import com.donatrack.frontend.dto.api.donaciones.PaginaDeDonantes;
import com.donatrack.frontend.dto.vistas.DonanteDto;
import com.donatrack.frontend.dto.vistas.MetricasDonanteDto;
import java.util.Optional;
import org.springframework.web.multipart.MultipartFile;

public interface DonanteService {

  PaginaDeDonantes obtenerDontantes(DonanteQuery query);

  DonanteDto obtenerDonantePorId(Long id);

  Optional<DonanteDto> obtenerMiPerfil();

  MetricasDonanteDto obtenerMetricasDeDonante(Long donanteId);

  Optional<MetricasDonanteDto> buscarMetricasDeDonante(Long donanteId);

  void importarDonantesPorCsv(MultipartFile file);
}

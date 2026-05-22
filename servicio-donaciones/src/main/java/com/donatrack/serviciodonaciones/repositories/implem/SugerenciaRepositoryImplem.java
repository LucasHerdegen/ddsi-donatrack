package com.donatrack.serviciodonaciones.repositories.implem;

import com.donatrack.serviciodonaciones.domain.asignaciondonaciones.SugerenciaAsignacion;
import com.donatrack.serviciodonaciones.dtos.asignacionDonaciones.SugerenciaAsignacionDto;
import com.donatrack.serviciodonaciones.repositories.SugerenciaRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class SugerenciaRepositoryImplem implements SugerenciaRepository {

  List<SugerenciaAsignacion> sugerencias = new ArrayList<>();

  private static final AtomicLong globalId = new AtomicLong(1L);

  @Override
  public SugerenciaAsignacion save(SugerenciaAsignacion sugerencia) {
    sugerencia.setId(globalId.getAndIncrement());
    sugerencias.add(sugerencia);
    return sugerencia;
  }

  @Override
  public SugerenciaAsignacion getSugerencia(Long id)
  {
    return sugerencias.stream().filter(s -> Objects.equals(s.getId(), id)).findFirst().orElse((null));
  }
}

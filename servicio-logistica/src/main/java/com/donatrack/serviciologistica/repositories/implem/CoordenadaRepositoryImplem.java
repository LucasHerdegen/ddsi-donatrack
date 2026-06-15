package com.donatrack.serviciologistica.repositories.implem;

import com.donatrack.serviciologistica.domain.transportes.Coordenada;
import com.donatrack.serviciologistica.repositories.CoordenadaRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Repository
public class CoordenadaRepositoryImplem implements CoordenadaRepository
{
  private final List<Coordenada> coordenadas = new ArrayList<>();
  private long nextId = 1;

  @Override
  public void guardar(Coordenada coordenada)
  {
    coordenada.setId(nextId++);
    this.coordenadas.add(coordenada);
  }

  @Override
  public Coordenada getUltimaCoordenada(Long camionId)
  {
    return this.coordenadas.stream()
        .filter(c -> c.getCamionId().equals(camionId))
        .reduce((first, second) -> second)
        .orElse(null);
  }

  @Override
  public List<Coordenada> getUltimasCoordenadas()
  {
    return this.coordenadas.stream()
        .collect(Collectors.toMap(
            Coordenada::getCamionId,
            c -> c,
            (first, second) -> second))
        .values()
        .stream()
        .toList();
  }
}

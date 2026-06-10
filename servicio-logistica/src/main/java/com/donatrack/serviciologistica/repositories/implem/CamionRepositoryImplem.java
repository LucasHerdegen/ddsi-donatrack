package com.donatrack.serviciologistica.repositories.implem;

import com.donatrack.serviciologistica.domain.transportes.Camion;
import com.donatrack.serviciologistica.repositories.CamionRepository;

import java.util.List;
import java.util.Objects;

public class CamionRepositoryImplem implements CamionRepository {

  private final static List<Camion> camiones = List.of();

  @Override
  public List<Camion> getCamionesDisponibles()
  {
    return camiones;
  }

  public Camion getCamionPorId(Long id)
  {
    return camiones.stream().filter(c -> Objects.equals(c.getId(), id)).findFirst().orElse(null);
  }
}

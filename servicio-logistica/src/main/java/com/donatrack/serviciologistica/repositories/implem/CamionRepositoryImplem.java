package com.donatrack.serviciologistica.repositories.implem;

import com.donatrack.serviciologistica.domain.transportes.Camion;
import com.donatrack.serviciologistica.repositories.CamionRepository;

import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Component;

@Component
public final class CamionRepositoryImplem implements CamionRepository {

  private final static List<Camion> camiones = List.of();

  @Override
  public List<Camion> getCamionesDisponibles() {
    return camiones;
  }

  public Camion getCamionPorId(Long id)
  {
    return camiones.stream().filter(c -> Objects.equals(c.getId(), id)).findFirst().orElse(null);
  }

  @Override
  public void guardarCamion(Camion camion) {
    Camion camionPorId = getCamionPorId(camion.getId());
    if (camionPorId != null)
    {
      this.eliminarCamion(camion);
    }
    camiones.add(camion);
  }

  @Override
  public void eliminarCamion(Camion camion) {
    if(camion.getId() == null)
    {
      return;
    }
    camiones.removeIf(c -> camion.getId().equals(c.getId()));
  }
}

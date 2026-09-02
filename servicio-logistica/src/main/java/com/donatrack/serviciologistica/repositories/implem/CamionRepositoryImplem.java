package com.donatrack.serviciologistica.repositories.implem;

import com.donatrack.serviciologistica.domain.transportes.Camion;
import com.donatrack.serviciologistica.repositories.CamionRepository;

import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Component;

@Component
public final class CamionRepositoryImplem implements CamionRepository {

  private final static List<Camion> camiones = new ArrayList<>();

  @PostConstruct
  public void init()
  {
    camiones.add(new Camion(1L, 50.0, 3.5, 1000.0, "ABC123"));
    camiones.add(new Camion(2L, 40.0, 3.0, 800.0, "XYZ456"));
    camiones.add(new Camion(3L, 60.0, 4.0, 1200.0, "DEF789"));
  }

  @Override
  public List<Camion> getCamionesDisponibles() {
    return List.copyOf(camiones);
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

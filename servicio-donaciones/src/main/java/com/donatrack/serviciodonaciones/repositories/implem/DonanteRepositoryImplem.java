package com.donatrack.serviciodonaciones.repositories.implem;

import com.donatrack.serviciodonaciones.domain.donantes.Donante;
import com.donatrack.serviciodonaciones.domain.donantes.Juridico;
import com.donatrack.serviciodonaciones.domain.donantes.Persona;
import com.donatrack.serviciodonaciones.repositories.DonanteRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Repository
public class DonanteRepositoryImplem implements DonanteRepository
{
  private static Long idGlobal = 0L;

  private static final List<Donante> donantes = new ArrayList<>(
      Arrays.asList(
          new Persona("Lucas", 1212, idGlobal++),
          new Juridico("Galeno", idGlobal++),
          new Persona("Juan Domingo Peron", 12, idGlobal++)
      )
  );

  @Override
  public Donante getDonante(Long id)
  {
    return donantes.stream().filter(d -> Objects.equals(d.getId(), id)).findFirst().orElse(null);
  }

  @Override
  public List<Donante> getDonantes()
  {
    return new ArrayList<>(donantes);
  }

  @Override
  public Donante createDonante(Donante donante)
  {
    donante.setId(idGlobal++);
    donantes.add(donante);

    return donante;
  }

  @Override
  public Donante updateDonante(Donante donante)
  {
    int index = -1;
    for (int i = 0; i < donantes.size(); i++)
    {
      if (Objects.equals(donantes.get(i).getId(), donante.getId()))
      {
        index = i;
        break;
      }
    }
    if (index != -1)
    {
      donantes.set(index, donante);
      return donante;
    }
    return null;
  }

  @Override
  public void deleteDonante(Long id)
  {
    donantes.removeIf(d -> Objects.equals(d.getId(), id));
  }
}

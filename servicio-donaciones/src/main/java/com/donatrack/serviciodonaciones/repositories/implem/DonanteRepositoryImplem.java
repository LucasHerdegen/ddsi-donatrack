package com.donatrack.serviciodonaciones.repositories.implem;

import com.donatrack.serviciodonaciones.domain.donantes.Donante;
import com.donatrack.serviciodonaciones.domain.donantes.TipoDonante;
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
          Donante.builder().id(idGlobal++).nombre("Lucas").documento(1212L).tipoDonante(TipoDonante.PERSONA).build(),
          Donante.builder().id(idGlobal++).razonSocial("Galeno").tipoDonante(TipoDonante.EMPRESA).build(),
          Donante.builder().id(idGlobal++).nombre("Juan Domingo Peron").documento(12L).tipoDonante(TipoDonante.PERSONA).build()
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

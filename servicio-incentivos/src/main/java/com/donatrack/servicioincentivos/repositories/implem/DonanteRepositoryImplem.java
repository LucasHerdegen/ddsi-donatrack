package com.donatrack.servicioincentivos.repositories.implem;

import com.donatrack.servicioincentivos.domain.donante.Colaborador;
import com.donatrack.servicioincentivos.domain.donante.Donante;
import com.donatrack.servicioincentivos.repositories.DonanteRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Repository;


@Repository
public class DonanteRepositoryImplem implements DonanteRepository {

  private static Long idGlobal = 0L;

  private static final List<Donante> donantes = new ArrayList<>(
      List.of(
          new Donante(idGlobal++, "Lautaro Narizzano", new Colaborador("Colaborador", List.of())),
          new Donante(idGlobal++, "Francisco Garcia", new Colaborador("Transformador", List.of())),
          new Donante(idGlobal++, "jefrey", new Colaborador("Transformador", List.of())),
          new Donante(idGlobal++, "carlos", new Colaborador("Transformador", List.of())),
          new Donante(idGlobal++, "adolfo", new Colaborador("Transformador", List.of()))
      )
  );

  @Override
  public Donante getDonante(Long id) {
    return donantes.stream()
        .filter(d -> Objects.equals(d.getId(), id))
        .findFirst()
        .orElse(null);
  }

  @Override
  public List<Donante> getAllDonantes() {
    return List.copyOf(donantes);
  }
}

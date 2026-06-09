package com.donatrack.serviciologistica.repositories.implem;

import com.donatrack.serviciologistica.domain.entregas.EntregaDiaria;
import com.donatrack.serviciologistica.repositories.EntregasRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;

@Repository
public class EntregasRepositoryImplem implements EntregasRepository
{
  private final static List<EntregaDiaria> entregasDiarias = List.of();

  @Override
  public EntregaDiaria getEntregaDiaria(Long id)
  {
    return entregasDiarias.stream().filter(e -> Objects.equals(e.getId(), id)).findFirst().orElse(null);
  }
}

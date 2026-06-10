package com.donatrack.serviciologistica.repositories.implem;

import com.donatrack.serviciologistica.domain.entregas.Entrega;
import com.donatrack.serviciologistica.domain.entregas.EntregaDiaria;
import com.donatrack.serviciologistica.domain.entregas.estados.Estado;
import com.donatrack.serviciologistica.domain.entregas.estados.TipoEstado;
import com.donatrack.serviciologistica.repositories.EntregasRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;

@Repository
public class EntregasRepositoryImplem implements EntregasRepository
{
  private final static List<EntregaDiaria> entregasDiarias = List.of();
  private final static List<Entrega> entregas = List.of();

  @Override
  public EntregaDiaria getEntregaDiaria(Long id)
  {
    return entregasDiarias.stream().filter(e -> Objects.equals(e.getId(), id)).findFirst().orElse(null);
  }

  @Override
  public List<Entrega> getEntregaPorEstado(Estado estado)
  {
    return entregas.stream().filter(e -> Objects.equals(e.getEstado(), estado)).toList();
  }

  @Override
  public Entrega getEntrega(Long id)
  {
    return entregas.stream().filter(e -> Objects.equals(e.getId(), id)).findFirst().orElse(null);
  }

  @Override
  public void guardarEntregaDiaria(EntregaDiaria entregaDiaria)
  {
    entregasDiarias.add(entregaDiaria);
  }
}

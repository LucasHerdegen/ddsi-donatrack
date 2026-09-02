package com.donatrack.serviciologistica.repositories.implem;

import com.donatrack.serviciologistica.domain.entregas.Entrega;
import com.donatrack.serviciologistica.domain.entregas.EntregaDiaria;
import com.donatrack.serviciologistica.domain.entregas.estados.Estado;
import com.donatrack.serviciologistica.domain.entregas.estados.TipoEstado;
import com.donatrack.serviciologistica.repositories.EntregasRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;

@Repository
public class EntregasRepositoryImplem implements EntregasRepository
{
  private final static List<EntregaDiaria> entregasDiarias = new ArrayList<>();
  private final static List<Entrega> entregas = new ArrayList<>();

  @Override
  public EntregaDiaria getEntregaDiaria(Long id)
  {
    return entregasDiarias.stream().filter(e -> Objects.equals(e.getId(), id)).findFirst().orElse(null);
  }

  @Override
  public EntregaDiaria getEntregaDiariaByEntregaId(Long entregaId)
  {
    return entregasDiarias.stream()
        .filter(ed -> ed.getEntregas().stream().anyMatch(e -> Objects.equals(e.getId(), entregaId)))
        .findFirst()
        .orElse(null);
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

  @Override
  public List<Entrega> getEntregas(Predicate<? super Entrega> predicate)
  {
    return entregas.stream().filter(predicate).toList();
  }

  @Override
  public void guardarEntrega(Entrega entrega)
  {
    entregas.add(entrega);
  }
}

package com.donatrack.serviciologistica.repositories;

import com.donatrack.serviciologistica.domain.entregas.Entrega;
import com.donatrack.serviciologistica.domain.entregas.EntregaDiaria;
import com.donatrack.serviciologistica.domain.entregas.estados.TipoEstado;

import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

public interface EntregasRepository
{
  EntregaDiaria getEntregaDiaria(Long id);

  EntregaDiaria getEntregaDiariaByEntregaId(Long entregaId);

  Entrega getEntrega(Long Id);

  void guardarEntregaDiaria(EntregaDiaria entregaDiaria);

  List<Entrega> getEntregas(Predicate<? super Entrega> predicate);

  void guardarEntrega(Entrega entrega);
}

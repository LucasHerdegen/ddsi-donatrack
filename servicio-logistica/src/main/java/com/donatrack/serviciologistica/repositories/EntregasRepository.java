package com.donatrack.serviciologistica.repositories;

import com.donatrack.serviciologistica.domain.entregas.Entrega;
import com.donatrack.serviciologistica.domain.entregas.EntregaDiaria;
import com.donatrack.serviciologistica.domain.entregas.estados.Estado;

import java.util.List;

public interface EntregasRepository
{
  EntregaDiaria getEntregaDiaria(Long id);

  List<Entrega> getEntregaPorEstado(Estado estado);

  Entrega getEntrega(Long Id);

  void guardarEntregaDiaria(EntregaDiaria entregaDiaria);
}

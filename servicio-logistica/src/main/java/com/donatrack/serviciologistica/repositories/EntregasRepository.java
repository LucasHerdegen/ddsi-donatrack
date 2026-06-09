package com.donatrack.serviciologistica.repositories;

import com.donatrack.serviciologistica.domain.entregas.EntregaDiaria;

public interface EntregasRepository
{
  EntregaDiaria getEntregaDiaria(Long id);
}

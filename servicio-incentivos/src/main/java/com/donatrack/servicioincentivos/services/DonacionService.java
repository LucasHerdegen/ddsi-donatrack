package com.donatrack.servicioincentivos.services;

import com.donatrack.servicioincentivos.domain.donante.Donante;
import com.donatrack.servicioincentivos.domain.donante.ResultadoDonacion;
import com.donatrack.servicioincentivos.domain.mision.Mision;
import com.donatrack.servicioincentivos.dto.DonacionEntregadaRequest;
import com.donatrack.servicioincentivos.dto.DonacionEventoRequest;
import com.donatrack.servicioincentivos.dto.DonacionResponse;

public interface DonacionService {
  DonacionResponse procesarEventoDonacion(DonacionEventoRequest request);

  void procesarDonacionEntregada(Long donacionId, DonacionEntregadaRequest request);

  ResultadoDonacion procesarResultadoDonacion(Mision misionSuperada, Donante donante);
}

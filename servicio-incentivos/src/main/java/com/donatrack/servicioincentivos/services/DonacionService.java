package com.donatrack.servicioincentivos.services;

import com.donatrack.servicioincentivos.dto.DonacionAsignadaEvento;
import com.donatrack.servicioincentivos.dto.DonacionEntregadaRequest;
import com.donatrack.servicioincentivos.dto.DonacionEventoRequest;
import com.donatrack.servicioincentivos.dto.DonacionFallidaEvento;
import com.donatrack.servicioincentivos.dto.DonacionResponse;

public interface DonacionService {
  DonacionResponse procesarEventoDonacion(DonacionEventoRequest request);

  void procesarDonacionEntregada(Long donacionId, DonacionEntregadaRequest request);

  void procesarDonacionAsignada(DonacionAsignadaEvento evento);

  void procesarDonacionFallida(DonacionFallidaEvento evento);
}

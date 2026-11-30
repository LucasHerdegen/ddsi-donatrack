package com.donatrack.frontend.services;

import com.donatrack.frontend.dto.api.logistica.RutaChoferApiDto;
import java.util.List;

public interface ChoferService {

  List<RutaChoferApiDto> obtenerRutasDelDia();

  void iniciarTraslado(String entregaDiariaId);

  void registrarFalla(Long entregaId, String motivo);

  default void regresarDeposito(Long entregaId) {
    throw new UnsupportedOperationException("No implementado");
  }
}

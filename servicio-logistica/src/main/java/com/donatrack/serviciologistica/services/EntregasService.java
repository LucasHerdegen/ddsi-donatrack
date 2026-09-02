package com.donatrack.serviciologistica.services;

import com.donatrack.serviciologistica.domain.entregas.estados.TipoEstado;
import com.donatrack.serviciologistica.dtos.entregas.EntregaConfirmadaDto;
import com.donatrack.serviciologistica.dtos.entregas.EntregaDto;

import java.util.List;

public interface EntregasService
{
  void empezarTraslado(Long entregaDiariaId);

  EntregaDto cargarFotos(Long entregaId, EntregaConfirmadaDto entregaConfirmadaDto);

  List<EntregaDto> obtenerEntregasPorEstado(TipoEstado tipoEstado);

  EntregaDto registrarFalla(Long entregaId);

  EntregaDto regresarDeposito(Long entregaId);
}

package com.donatrack.serviciologistica.services;

import com.donatrack.serviciologistica.dtos.entregas.EntregaConfirmadaDto;

public interface EntregasService
{
  void empezarTraslado(Long entregaDiariaId);
  void confirmarEntrega(Long entregaId);
  void cargarFotos(Long entregaId, EntregaConfirmadaDto entregaConfirmadaDto);
}

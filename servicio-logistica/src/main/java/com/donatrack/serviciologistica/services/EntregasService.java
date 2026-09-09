package com.donatrack.serviciologistica.services;

import com.donatrack.serviciologistica.domain.entregas.estados.TipoEstado;
import com.donatrack.serviciologistica.dtos.entregas.EntregaConfirmadaDto;
import com.donatrack.serviciologistica.dtos.entregas.EntregaDto;
import org.bson.types.ObjectId;

import java.util.List;

public interface EntregasService
{
  void empezarTraslado(ObjectId entregaDiariaId);

  EntregaDto cargarFotos(ObjectId entregaId, EntregaConfirmadaDto entregaConfirmadaDto);

  List<EntregaDto> obtenerEntregasPorEstado(TipoEstado tipoEstado);

  EntregaDto registrarFalla(ObjectId entregaId);

  EntregaDto regresarDeposito(ObjectId entregaId);
}

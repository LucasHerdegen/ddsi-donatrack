package com.donatrack.serviciologistica.services;

import com.donatrack.serviciologistica.domain.entregas.estados.TipoEstado;
import com.donatrack.serviciologistica.dtos.donaciones.DonacionAsignadaRequest;
import com.donatrack.serviciologistica.dtos.entregas.EntregaConfirmadaDto;
import com.donatrack.serviciologistica.dtos.entregas.EntregaDto;
import com.donatrack.serviciologistica.dtos.rutas.RutaDiariaDto;
import org.bson.types.ObjectId;

import java.time.LocalDate;
import java.util.List;

public interface EntregasService
{
  void crearEntregaConDonacion(DonacionAsignadaRequest donacion);

  void empezarTraslado(ObjectId entregaDiariaId);

  EntregaDto cargarFotos(Long entregaId, EntregaConfirmadaDto entregaConfirmadaDto);

  List<EntregaDto> obtenerEntregasPorEstado(TipoEstado tipoEstado);

  List<RutaDiariaDto> obtenerRutasDiarias(LocalDate fecha);

  default EntregaDto registrarFalla(Long entregaId)
  {
    return registrarFalla(entregaId, null);
  }

  EntregaDto registrarFalla(Long entregaId, String motivo);

  EntregaDto regresarDeposito(Long entregaId);
}

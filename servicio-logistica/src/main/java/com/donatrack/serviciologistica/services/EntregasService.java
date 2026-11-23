package com.donatrack.serviciologistica.services;

import com.donatrack.serviciologistica.domain.entregas.estados.TipoEstado;
import com.donatrack.serviciologistica.dtos.donaciones.DonacionAsignadaRequest;
import com.donatrack.serviciologistica.dtos.entregas.EntregaConfirmadaDto;
import com.donatrack.serviciologistica.dtos.entregas.EntregaDto;
import com.donatrack.serviciologistica.dtos.rutas.RutaChoferDto;
import com.donatrack.serviciologistica.dtos.rutas.RutaDiariaDto;
import java.time.LocalDate;
import java.util.List;
import org.bson.types.ObjectId;

public interface EntregasService {
  void crearEntregaConDonacion(DonacionAsignadaRequest donacion);

  void empezarTraslado(ObjectId entregaDiariaId);

  EntregaDto cargarFotos(Long entregaId, EntregaConfirmadaDto entregaConfirmadaDto);

  List<EntregaDto> obtenerEntregasPorEstado(TipoEstado tipoEstado);

  List<RutaDiariaDto> obtenerRutasDiarias(LocalDate fecha);

  List<RutaChoferDto> obtenerRutasChofer();

  EntregaDto registrarFalla(Long entregaId, String motivo);

  EntregaDto regresarDeposito(Long entregaId);

  void planificarRutasAsync();
}

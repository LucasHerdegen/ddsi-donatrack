package com.donatrack.frontend.services;

import com.donatrack.frontend.dto.api.donaciones.BatchJobResultDto;
import com.donatrack.frontend.dto.api.donaciones.ComandoTransicion;
import com.donatrack.frontend.dto.api.donaciones.DonacionSegmentadaDto;
import com.donatrack.frontend.dto.vistas.RankingNecesidadesDto;
import com.donatrack.frontend.forms.AsignacionForm;
import com.donatrack.frontend.forms.DonacionForm;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;

public interface DonacionService {

  int crearDonacion(DonacionForm donacionForm);

  Page<DonacionSegmentadaDto> obtenerDonacionesEnDeposito(Long numPag);

  default List<DonacionSegmentadaDto> obtenerDonacionesEntregaFallida() {
    return List.of();
  }

  default Optional<DonacionSegmentadaDto> obtenerDonacionSegmentadaPorId(Long donacionSegmentadaId) {
    return Optional.empty();
  }

  List<RankingNecesidadesDto> obtenerRankingAlgoritmos(Long donacionSegmentadaId);

  void asignarDonacion(AsignacionForm asignacionForm);

  BatchJobResultDto ejecutarAsignacion();

  void cambiarEstado(Long donacionId, ComandoTransicion tipoEstadoDonacion);
}

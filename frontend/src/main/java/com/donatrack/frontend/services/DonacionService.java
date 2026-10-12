package com.donatrack.frontend.services;

import com.donatrack.frontend.dto.vistas.DonacionDto;
import com.donatrack.frontend.forms.DonacionForm;
import java.util.List;
import com.donatrack.frontend.dto.api.donaciones.DonacionSegmentadaDto;
import com.donatrack.frontend.forms.AsignacionForm;
import com.donatrack.frontend.dto.vistas.RankingAlgoritmoDto;

import org.springframework.data.domain.Page;

public interface DonacionService {
    void crearDonacion(DonacionForm donacionForm);
    Page<DonacionSegmentadaDto> obtenerDonacionesEnDeposito(Long numPag);
    List<RankingAlgoritmoDto> obtenerRankingAlgoritmos(Long donacionSegmentadaId);
    void marcarDonacionComoVencida(Long id);
    void asignarDonacion(AsignacionForm asignacionForm);
    void ejecutarAsignacion();
}

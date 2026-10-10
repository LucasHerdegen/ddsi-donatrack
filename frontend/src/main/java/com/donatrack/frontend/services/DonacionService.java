package com.donatrack.frontend.services;

import com.donatrack.frontend.dto.vistas.DonacionDto;
import com.donatrack.frontend.forms.DonacionForm;
import java.util.List;
import com.donatrack.frontend.dto.api.donaciones.DonacionSegmentadaDto;
import com.donatrack.frontend.dto.vistas.RankingAlgoritmoDto;

public interface DonacionService {
    void crearDonacion(DonacionForm donacionForm);
    DonacionDto obtenerDonaciones();
    List<DonacionSegmentadaDto> obtenerDonacionesPendientesAsignacion(Long numPag);
    int obtenerTotalPaginasDonacionesPendientesAsignacion();
    List<DonacionSegmentadaDto> obtenerDonacionesEnDeposito(Long numPag);
    int obtenerTotalPaginasDonacionesEnDeposito();
    List<RankingAlgoritmoDto> obtenerRankingAlgoritmos(Long donacionSegmentadaId);
    void marcarDonacionComoVencida(Long id);
}

package com.donatrack.frontend.services;

import com.donatrack.frontend.dto.vistas.DonanteDto;
import com.donatrack.frontend.dto.vistas.MetricasDonanteDto;
import com.donatrack.frontend.dto.vistas.TipoDonante;

import java.util.List;

public interface DonanteService {
    List<DonanteDto> obtenerDontantes(Long numPag, String query, TipoDonante tipoDonante);
    int obtenerTotalPaginas(String query, TipoDonante tipoDonante);
    DonanteDto obtenerDonantePorId(Long id);

    MetricasDonanteDto obtenerMetricasDeDonante(Long donanteId);
}

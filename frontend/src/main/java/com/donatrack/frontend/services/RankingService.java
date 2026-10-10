package com.donatrack.frontend.services;

import com.donatrack.frontend.dto.vistas.DonanteRankingDto;
import java.util.List;

public interface RankingService {

    List<DonanteRankingDto> obtenerRanking(Long anio, Long mes, Long numPag);
    
    int obtenerTotalPaginas(Long anio, Long mes);

}

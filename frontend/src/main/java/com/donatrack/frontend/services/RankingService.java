package com.donatrack.frontend.services;

import com.donatrack.frontend.dto.api.incentivos.RankingQuery;
import com.donatrack.frontend.dto.vistas.DonanteRankingDto;
import com.donatrack.frontend.dto.vistas.RankingExistenteDto;
import org.springframework.data.domain.Page;

import java.util.List;

public interface RankingService {

    Page<DonanteRankingDto> obtenerRanking(Long anio, Long mes, RankingQuery query);

    List<RankingExistenteDto> obtenerRankingsExistentes();
}

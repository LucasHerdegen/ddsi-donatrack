package com.donatrack.frontend.services.implems;

import com.donatrack.frontend.dto.vistas.DonanteRankingDto;
import com.donatrack.frontend.dto.vistas.RankingExistenteDto;
import com.donatrack.frontend.services.RankingService;
import java.util.List;
import org.springframework.stereotype.Service;
import com.donatrack.frontend.mocks.DatosDeEjemplo;

@Service
public class RankingServiceImplem implements RankingService {

    private static final int PAGE_SIZE = 6;

    @Override
    public List<DonanteRankingDto> obtenerRanking(Long anio, Long mes, Long numPag) {
        if (numPag == null || numPag < 1) {
            numPag = 1L;
        }
        
        List<DonanteRankingDto> allData = DatosDeEjemplo.ranking();
        
        int fromIndex = (int) ((numPag - 1) * PAGE_SIZE);
        if (fromIndex >= allData.size()) {
            return List.of();
        }
        
        int toIndex = Math.min(fromIndex + PAGE_SIZE, allData.size());
        return allData.subList(fromIndex, toIndex);
    }
    
    @Override
    public int obtenerTotalPaginas(Long anio, Long mes) {
        List<DonanteRankingDto> allData = DatosDeEjemplo.ranking();
        return (int) Math.ceil((double) allData.size() / PAGE_SIZE);
    }

    @Override
    public List<RankingExistenteDto> obtenerRankingsExistentes() {
        return List.of(new RankingExistenteDto(2012,1), new RankingExistenteDto(2012,4), new RankingExistenteDto(2014,1));
    }
}

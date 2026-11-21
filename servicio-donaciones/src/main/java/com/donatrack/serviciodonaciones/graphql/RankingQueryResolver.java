package com.donatrack.serviciodonaciones.graphql;

import com.donatrack.serviciodonaciones.dtos.asignacionDonaciones.RankingNecesidadesDto;
import com.donatrack.serviciodonaciones.services.RankingNecesidadesService;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class RankingQueryResolver {

    private final RankingNecesidadesService rankingNecesidadesService;

    public RankingQueryResolver(RankingNecesidadesService rankingNecesidadesService) {
        this.rankingNecesidadesService = rankingNecesidadesService;
    }

    @QueryMapping
    public List<RankingNecesidadesDto> rankingsPorDonacion(@Argument Long donacionId) {
        return rankingNecesidadesService.getRankingsPorDonacion(donacionId);
    }
}

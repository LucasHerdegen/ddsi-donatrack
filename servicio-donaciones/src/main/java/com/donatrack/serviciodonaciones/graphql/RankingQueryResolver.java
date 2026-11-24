package com.donatrack.serviciodonaciones.graphql;

import com.donatrack.serviciodonaciones.dtos.asignacionDonaciones.RankingNecesidadesDto;
import com.donatrack.serviciodonaciones.services.RankingNecesidadesService;
import graphql.GraphQLContext;
import java.util.List;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

@Controller
public class RankingQueryResolver {

  private final RankingNecesidadesService rankingNecesidadesService;
  private final GraphQlAuthorizationService authorizationService;

  public RankingQueryResolver(
      RankingNecesidadesService rankingNecesidadesService,
      GraphQlAuthorizationService authorizationService) {
    this.rankingNecesidadesService = rankingNecesidadesService;
    this.authorizationService = authorizationService;
  }

  @QueryMapping
  public List<RankingNecesidadesDto> rankingsPorDonacion(
      @Argument Long donacionId,
      GraphQLContext context) {
    authorizationService.requerirAdmin(context);
    return rankingNecesidadesService.getRankingsPorDonacion(donacionId);
  }
}

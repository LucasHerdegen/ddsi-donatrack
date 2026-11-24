package com.donatrack.frontend.services.implems;

import com.donatrack.frontend.dto.api.RestPage;
import com.donatrack.frontend.dto.api.incentivos.RankingQuery;
import com.donatrack.frontend.dto.vistas.DonanteRankingDto;
import com.donatrack.frontend.dto.vistas.RankingExistenteDto;
import com.donatrack.frontend.exceptions.BackendNoDisponibleException;
import com.donatrack.frontend.services.RankingService;
import java.util.Arrays;
import java.util.List;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class RankingServiceImplem implements RankingService {

  private static final ParameterizedTypeReference<RestPage<DonanteRankingDto>> TIPO_PAGINA_RANKING =
      new ParameterizedTypeReference<>() {};

  private final RestClient restClient;

  public RankingServiceImplem(RestClient restClient) {
    this.restClient = restClient;
  }

  @Override
  public Page<DonanteRankingDto> obtenerRanking(Long anio, Long mes, RankingQuery query) {
    if (anio == null || mes == null) {
      return Page.empty();
    }

    RankingQuery queryFinal = query != null ? query : new RankingQuery();

    try {
      Page<DonanteRankingDto> response = this.restClient.get()
          .uri(uriBuilder -> uriBuilder
              .path("/api/ranking/" + anio + "/" + mes)
              .queryParams(queryFinal.toQueryParams())
              .build())
          .retrieve()
          .body(TIPO_PAGINA_RANKING);

      return response != null ? response : Page.empty();
    } catch (HttpClientErrorException.NotFound e) {
      return Page.empty();
    } catch (RestClientException e) {
      throw new BackendNoDisponibleException(
          "El servicio de incentivos no está disponible al consultar el ranking");
    }
  }

  @Override
  public List<RankingExistenteDto> obtenerRankingsExistentes() {
    try {
      RankingExistenteDto[] response = this.restClient.get()
          .uri("/api/ranking/existentes")
          .retrieve()
          .body(RankingExistenteDto[].class);

      return response != null ? Arrays.asList(response) : List.of();
    } catch (RestClientException e) {
      throw new BackendNoDisponibleException(
          "El servicio de incentivos no está disponible al listar rankings existentes");
    }
  }
}

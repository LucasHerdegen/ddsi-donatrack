package com.donatrack.frontend.services.implems;

import com.donatrack.frontend.dto.api.donaciones.DonanteQuery;
import com.donatrack.frontend.dto.api.donaciones.PaginaDeDonantes;
import com.donatrack.frontend.dto.vistas.DonanteDto;
import com.donatrack.frontend.dto.vistas.MetricasDonanteDto;
import com.donatrack.frontend.services.DonanteService;
import com.donatrack.frontend.services.GraphQLDonacionesService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class DonanteServiceImplem implements DonanteService {

    private static final Logger log = LoggerFactory.getLogger(DonanteServiceImplem.class);

    private final RestClient restClient;
    private final GraphQLDonacionesService graphQLDonacionesService;

    public DonanteServiceImplem(RestClient restClient, GraphQLDonacionesService graphQLDonacionesService) {
        this.restClient = restClient;
        this.graphQLDonacionesService = graphQLDonacionesService;
    }

    @Override
    public PaginaDeDonantes obtenerDontantes(DonanteQuery query) {
        DonanteQuery queryFinal = query != null ? query : new DonanteQuery();

        // 1. Intentar vía GraphQL
        try {
            Page<DonanteDto> graphQLPage =
                graphQLDonacionesService.obtenerDonantes(
                    queryFinal.getNombre(),
                    queryFinal.getApellido(),
                    queryFinal.getTipoDonante() != null ? queryFinal.getTipoDonante().name() : null,
                    queryFinal.getPage(),
                    queryFinal.getSize()
                );

            if (graphQLPage != null) {
                return new PaginaDeDonantes(
                    graphQLPage.getContent(),
                    graphQLPage.getTotalPages(),
                    graphQLPage.getTotalElements(),
                    graphQLPage.getSize(),
                    graphQLPage.getNumber() + 1
                );
            }
        } catch (Exception e) {
            log.warn("Error consultando donantes vía GraphQL, usando REST como fallback: {}", e.getMessage());
        }

        // 2. Fallback a REST
        try {
            PaginaDeDonantes pagina = this.restClient.get()
                .uri(builder -> builder.path("/api/donantes")
                    .queryParams(queryFinal.toQueryParams())
                    .build())
                .retrieve()
                .body(PaginaDeDonantes.class);
            if (pagina != null) {
                return pagina;
            }
        } catch (RestClientException e) {
            log.warn("Error consultando donantes vía REST: {}", e.getMessage());
        }

        return new PaginaDeDonantes(List.of(), 1, 0, queryFinal.getSize(), queryFinal.getPage());
    }

    @Override
    public DonanteDto obtenerDonantePorId(Long id) {
        if (id == null) {
            return null;
        }
        // 1. Intentar vía GraphQL
        try {
            DonanteDto donante = graphQLDonacionesService.obtenerDonantePorId(id);
            if (donante != null) {
                return donante;
            }
        } catch (Exception e) {
            log.warn("Error consultando donante {} vía GraphQL, usando REST como fallback: {}", id, e.getMessage());
        }

        // 2. Fallback a REST
        try {
            return this.restClient.get()
                .uri("/api/donantes/{id}", id)
                .retrieve()
                .body(DonanteDto.class);
        } catch (RestClientException e) {
            log.warn("Error consultando donante {} vía REST: {}", id, e.getMessage());
            return null;
        }
    }

    @Override
    public MetricasDonanteDto obtenerMetricasDeDonante(Long donanteId) {
        MetricasDonanteDto vacias = new MetricasDonanteDto(0L, 0L, 0, Map.of());
        if (donanteId == null) {
            return vacias;
        }
        try {
            MetricasDonanteDto metricas = this.restClient.get()
                .uri("/api/donantes/{id}/metricas", donanteId)
                .retrieve()
                .body(MetricasDonanteDto.class);
            return metricas != null ? metricas : vacias;
        } catch (RestClientException e) {
            return vacias;
        }
    }

    @Override
    public Optional<MetricasDonanteDto> buscarMetricasDeDonante(Long donanteId) {
        if (donanteId == null) {
            return Optional.empty();
        }
        try {
            return Optional.ofNullable(this.restClient.get()
                .uri("/api/donantes/{id}/metricas", donanteId)
                .retrieve()
                .body(MetricasDonanteDto.class));
        } catch (RestClientException e) {
            return Optional.empty();
        }
    }

    @Override
    public void importarDonantesPorCsv(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("El archivo CSV no puede ser nulo ni estar vacío");
        }

        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw new RuntimeException("Error al leer el archivo CSV", e);
        }

        ByteArrayResource resource = new ByteArrayResource(bytes) {
            @Override
            public String getFilename() {
                return file.getOriginalFilename() != null ? file.getOriginalFilename() : "donantes.csv";
            }
        };

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", resource);

        this.restClient.post()
            .uri("/api/donantes/csv")
            .contentType(MediaType.MULTIPART_FORM_DATA)
            .body(body)
            .retrieve()
            .toBodilessEntity();
    }
}


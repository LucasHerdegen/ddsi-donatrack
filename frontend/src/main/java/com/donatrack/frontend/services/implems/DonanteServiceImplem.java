package com.donatrack.frontend.services.implems;

import com.donatrack.frontend.dto.api.donaciones.DonanteQuery;
import com.donatrack.frontend.dto.api.donaciones.PaginaDeDonantes;
import com.donatrack.frontend.dto.vistas.DonanteDto;
import com.donatrack.frontend.dto.vistas.MetricasDonanteDto;
import com.donatrack.frontend.services.DonanteService;
import com.donatrack.frontend.services.GraphQLDonacionesService;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class DonanteServiceImplem implements DonanteService {

    private final RestClient restClient;
    private final GraphQLDonacionesService graphQLDonacionesService;

    public DonanteServiceImplem(RestClient restClient, GraphQLDonacionesService graphQLDonacionesService) {
        this.restClient = restClient;
        this.graphQLDonacionesService = graphQLDonacionesService;
    }

    @Override
    public PaginaDeDonantes obtenerDontantes(DonanteQuery query) {
        DonanteQuery queryFinal = query != null ? query : new DonanteQuery();

        // Usar GraphQL para consultar donantes
        Page<DonanteDto> graphQLPage =
            graphQLDonacionesService.obtenerDonantes(
                queryFinal.getNombre(),
                queryFinal.getApellido(),
                queryFinal.getTipoDonante() != null ? queryFinal.getTipoDonante().name() : null,
                queryFinal.getPage(),
                queryFinal.getSize()
            );

        if (graphQLPage == null) {
            return new PaginaDeDonantes(List.of(), 0, 0, 0, 0);
        }

        return new PaginaDeDonantes(
            graphQLPage.getContent(),
            graphQLPage.getTotalPages(),
            graphQLPage.getTotalElements(),
            graphQLPage.getSize(),
            graphQLPage.getNumber() + 1
        );
    }

    @Override
    public DonanteDto obtenerDonantePorId(Long id) {
        if (id == null) {
            return null;
        }
        // Usar GraphQL para consultar donante por ID
        return graphQLDonacionesService.obtenerDonantePorId(id);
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


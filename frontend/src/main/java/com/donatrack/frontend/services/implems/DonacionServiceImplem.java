package com.donatrack.frontend.services.implems;

import com.donatrack.frontend.dto.api.donaciones.*;
import com.donatrack.frontend.dto.vistas.BienDto;
import com.donatrack.frontend.dto.vistas.DonacionDto;
import com.donatrack.frontend.forms.DonacionForm;
import com.donatrack.frontend.services.DonacionService;
import com.donatrack.frontend.services.GraphQLDonacionesService;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Objects;
import com.donatrack.frontend.dto.api.RestPage;
import com.donatrack.frontend.forms.AsignacionForm;
import com.donatrack.frontend.dto.vistas.RankingNecesidadesDto;
import com.donatrack.frontend.mocks.DatosDeEjemplo;
import org.springframework.core.ParameterizedTypeReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.client.RestClientException;


@Service
public class DonacionServiceImplem implements DonacionService {

    private static final Logger log = LoggerFactory.getLogger(DonacionServiceImplem.class);

    private final RestClient restClient;
    private final GraphQLDonacionesService graphQLDonacionesService;

    public DonacionServiceImplem(RestClient restClient, GraphQLDonacionesService graphQLDonacionesService) {
        this.restClient = restClient;
        this.graphQLDonacionesService = graphQLDonacionesService;
    }

    @Override
    public void crearDonacion(DonacionForm donacionForm) {
        if (donacionForm == null) {
            throw new IllegalArgumentException("El formulario de donación no puede ser nulo");
        }

        List<BienDto> bienes = donacionForm.getBienes() == null ? List.of() :
            donacionForm.getBienes().stream()
                .filter(Objects::nonNull)
                .map(b -> new BienDto(
                    b.getDescripcion(),
                    b.getFoto(),
                    b.getMagnitud(),
                    b.getCantidad(),
                    b.getSubcategoria() != null ? b.getSubcategoria().trim() : null,
                    b.isPerecedero(),
                    b.isEsNuevo(),
                    b.getFechaVencimiento()
                ))
                .toList();

        DonacionDto donacionDto = new DonacionDto(
            donacionForm.getDonanteId(),
            donacionForm.getDescripcion(),
            bienes
        );

        this.restClient.post()
            .uri("/api/donaciones")
            .contentType(MediaType.APPLICATION_JSON)
            .body(donacionDto)
            .retrieve()
            .toBodilessEntity();
    }


    private static final int PAGE_SIZE = 6;

    @Override
    public Page<DonacionSegmentadaDto> obtenerDonacionesEnDeposito(Long numPag) {
        long pagina = (numPag == null || numPag < 1) ? 1L : numPag;

        // 1. Intentar vía GraphQL
        try {
            Page<DonacionSegmentadaDto> graphQLPage = graphQLDonacionesService.obtenerDonacionesSegmentadas(
                    "EN_DEPOSITO",
                    null,
                    null,
                    null,
                    null,
                    null,
                    (int) pagina,
                    PAGE_SIZE
            );
            if (graphQLPage != null) {
                return graphQLPage;
            }
        } catch (Exception e) {
            log.warn("Error consultando donaciones en depósito vía GraphQL, usando REST como fallback: {}", e.getMessage());
        }

        // 2. Fallback a REST
        try {
            PaginaDeDonaciones restPage = this.restClient.get()
                    .uri(builder -> builder.path("/api/donaciones/segmentadas")
                            .queryParam("estado", "EN_DEPOSITO")
                            .queryParam("page", pagina)
                            .queryParam("size", PAGE_SIZE)
                            .build())
                    .retrieve()
                    .body(PaginaDeDonaciones.class);
            if (restPage != null) {
                return new PageImpl<>(
                        restPage.content(),
                        PageRequest.of((int) pagina - 1, PAGE_SIZE),
                        restPage.obtenerTotalElements()
                );
            }
        } catch (RestClientException e) {
            log.warn("Error consultando donaciones en depósito vía REST: {}", e.getMessage());
        }

        return Page.empty();
    }

    @Override
    public List<RankingNecesidadesDto> obtenerRankingAlgoritmos(Long donacionSegmentadaId) {
        if (donacionSegmentadaId == null) {
            return List.of();
        }

        // 1. Intentar vía GraphQL
        try {
            List<RankingNecesidadesDto> response = graphQLDonacionesService.obtenerRankingsPorDonacion(
                    donacionSegmentadaId);
            if (response != null) {
                return response;
            }
        } catch (Exception e) {
            log.warn("Error consultando rankings por donación {} vía GraphQL, usando REST como fallback: {}",
                    donacionSegmentadaId, e.getMessage());
        }

        // 2. Fallback a REST
        try {
            RankingNecesidadesDto[] response = this.restClient.get()
                    .uri("/api/rankings/donacion/{id}", donacionSegmentadaId)
                    .retrieve()
                    .body(RankingNecesidadesDto[].class);
            return response != null ? List.of(response) : List.of();
        } catch (RestClientException e) {
            log.warn("Error consultando rankings por donación {} vía REST: {}", donacionSegmentadaId, e.getMessage());
            return List.of();
        }
    }


    @Override
    public void asignarDonacion(AsignacionForm asignacionForm) {
        if (asignacionForm == null) {
            throw new IllegalArgumentException("El formulario de asignación no puede ser nulo");
        }

        AsignacionRankingRequestDto requestDto = new AsignacionRankingRequestDto(
            asignacionForm.getDonacionId(),
            asignacionForm.getNecesidadMaterialId()
        );

        try {
            this.restClient.post()
                .uri("/api/rankings/asignacion")
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestDto)
                .retrieve()
                .toBodilessEntity();
        } catch (RestClientException e) {
            // Se captura para evitar romper el flujo si el servicio responde con error
        }
    }

    @Override
    public void ejecutarAsignacion() {
        try {
            this.restClient.post()
                .uri("/api/rankings/ejecucion")
                .retrieve()
                .toBodilessEntity();
        } catch (RestClientException e) {
            // Se captura para evitar romper el flujo si el servicio responde con error
        }
    }

    @Override
    public void cambiarEstado(Long donacionId, ComandoTransicion tipoEstadoDonacion) {
        if (donacionId == null || tipoEstadoDonacion == null) {
            throw new IllegalArgumentException("El ID de la donación y el comando de transición no pueden ser nulos");
        }

        ComandoTransicionDto comandoTransicionDto = new ComandoTransicionDto(
            tipoEstadoDonacion,
            null,
            null,
            null
        );

        try {
            this.restClient.post()
                .uri("/api/donaciones/segmentadas/{id}/transiciones", donacionId)
                .contentType(MediaType.APPLICATION_JSON)
                .body(comandoTransicionDto)
                .retrieve()
                .toBodilessEntity();
        } catch (RestClientException e) {
            // Se captura para evitar romper el flujo si el servicio responde con error
        }
    }
}

package com.donatrack.frontend.services.implems;

import com.donatrack.frontend.dto.api.donaciones.*;
import com.donatrack.frontend.dto.vistas.BienDto;
import com.donatrack.frontend.dto.vistas.DonacionDto;
import com.donatrack.frontend.forms.DonacionForm;
import com.donatrack.frontend.services.DonacionService;
import org.springframework.beans.factory.annotation.Qualifier;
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
import org.springframework.data.domain.Page;
import org.springframework.web.client.RestClientException;


@Service
public class DonacionServiceImplem implements DonacionService {

    private final RestClient restClient;

    public DonacionServiceImplem(@Qualifier("restClientDonaciones") RestClient restClient) {
        this.restClient = restClient;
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
        if (numPag == null || numPag < 1) {
            numPag = 1L;
        }

        DonacionSegmentadaQuery query = DonacionSegmentadaQuery.builder()
            .page(numPag.intValue())
            .size(PAGE_SIZE)
            .estado(TipoEstadoDonacion.EN_DEPOSITO)
            .build();

        try {
            Page<DonacionSegmentadaDto> response = this.restClient.get()
                .uri(uriBuilder -> uriBuilder
                    .path("/api/donaciones/segmentadas")
                    .queryParams(query.toQueryParams())
                    .build())
                .retrieve()
                .body(new ParameterizedTypeReference<RestPage<DonacionSegmentadaDto>>() {});

            return response != null ? response : Page.empty();
        } catch (RestClientException e) {
            return Page.empty();
        }
    }

    @Override
    public List<RankingNecesidadesDto> obtenerRankingAlgoritmos(Long donacionSegmentadaId) {
        if (donacionSegmentadaId == null) {
            return List.of();
        }

        try {
            List<RankingNecesidadesDto> response = this.restClient.get()
                .uri("/api/rankings/{id}", donacionSegmentadaId)
                .retrieve()
                .body(new ParameterizedTypeReference<List<RankingNecesidadesDto>>() {});

            return response != null ? response : List.of();
        } catch (RestClientException e) {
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

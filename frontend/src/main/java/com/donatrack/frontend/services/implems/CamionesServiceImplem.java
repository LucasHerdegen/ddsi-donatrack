package com.donatrack.frontend.services.implems;

import com.donatrack.frontend.dto.api.logistica.CamionQuery;
import com.donatrack.frontend.dto.api.logistica.PaginaDeCamiones;
import com.donatrack.frontend.dto.vistas.CamionDto;
import com.donatrack.frontend.forms.CamionForm;
import com.donatrack.frontend.services.CamionesService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;

@Service
public class CamionesServiceImplem implements CamionesService {

    private static final Logger log = LoggerFactory.getLogger(CamionesServiceImplem.class);

    private final RestClient restClientLogistica;

    public CamionesServiceImplem(@Qualifier("restClientLogistica") RestClient restClientLogistica) {
        this.restClientLogistica = restClientLogistica;
    }

    @Override
    public PaginaDeCamiones obtenerCamiones(CamionQuery query) {
        CamionQuery queryFinal = query != null ? query : new CamionQuery();
        try {
            PaginaDeCamiones pagina = restClientLogistica.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/camiones")
                            .queryParams(queryFinal.toQueryParams())
                            .build())
                    .retrieve()
                    .body(PaginaDeCamiones.class);
            return pagina != null ? pagina : new PaginaDeCamiones(List.of(), 0, 0, 0, 0);
        } catch (RestClientException ex) {
            log.warn("No se pudieron obtener los camiones desde servicio-logistica", ex);
            return new PaginaDeCamiones(List.of(), 0, 0, 0, 0);
        }
    }

    @Override
    public List<CamionDto> obtenerCamiones() {
        return obtenerCamiones(new CamionQuery()).content();
    }

    @Override
    public CamionDto obtenerCamion(String camionId) {
        try {
            return restClientLogistica.get()
                    .uri("/api/camiones/{id}", camionId)
                    .retrieve()
                    .body(CamionDto.class);
        } catch (RestClientException ex) {
            log.warn("No se pudo obtener el camion {} desde servicio-logistica", camionId, ex);
            return null;
        }
    }

    @Override
    public void crearCamion(CamionForm camionForm) {
        restClientLogistica.post()
                .uri("/api/camiones")
                .body(camionForm)
                .retrieve()
                .toBodilessEntity();
    }

    @Override
    public void modificarCamion(String id, CamionForm camionForm) {
        CamionDto dto = new CamionDto(
                id,
                camionForm.getVolumen(),
                camionForm.getAltura(),
                camionForm.getCapacidadCarga(),
                camionForm.getPatente()
        );
        restClientLogistica.patch()
                .uri("/api/camiones/{id}", id)
                .body(dto)
                .retrieve()
                .toBodilessEntity();
    }

    @Override
    public void eliminarCamion(String camionId) {
        restClientLogistica.delete()
                .uri("/api/camiones/{id}", camionId)
                .retrieve()
                .toBodilessEntity();
    }
}

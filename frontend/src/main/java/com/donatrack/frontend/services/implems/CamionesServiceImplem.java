package com.donatrack.frontend.services.implems;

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
    public List<CamionDto> obtenerCamiones() {
        try {
            List<CamionDto> camiones = restClientLogistica.get()
                    .uri("/api/camiones")
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<CamionDto>>() {});
            return camiones != null ? camiones : List.of();
        } catch (RestClientException ex) {
            log.warn("No se pudieron obtener los camiones desde servicio-logistica", ex);
            return List.of();
        }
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

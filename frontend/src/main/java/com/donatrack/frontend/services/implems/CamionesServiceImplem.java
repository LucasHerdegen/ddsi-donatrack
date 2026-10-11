package com.donatrack.frontend.services.implems;

import com.donatrack.frontend.dto.vistas.CamionDto;
import com.donatrack.frontend.forms.CamionForm;
import com.donatrack.frontend.services.CamionesService;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;

@Service
public class CamionesServiceImplem implements CamionesService {

    private final RestClient restClientLogistica;

    public CamionesServiceImplem(RestClient restClientLogistica) {
        this.restClientLogistica = restClientLogistica;
    }

    @Override
    public List<CamionDto> obtenerCamiones() {
        return restClientLogistica.get()
                .uri("/api/camiones")
                .retrieve()
                .body(new ParameterizedTypeReference<List<CamionDto>>() {});
    }

    @Override
    public CamionDto obtenerCamion(String camionId) {
        return restClientLogistica.get()
                .uri("/api/camiones/{id}", camionId)
                .retrieve()
                .body(CamionDto.class);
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

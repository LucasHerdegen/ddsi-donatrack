package com.donatrack.frontend.services.implems;

import com.donatrack.frontend.dto.vistas.CamionDto;
import com.donatrack.frontend.forms.CamionForm;
import com.donatrack.frontend.services.CamionesService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import com.donatrack.frontend.mocks.DatosDeEjemplo;

@Service
public class CamionesServiceImplem implements CamionesService {

    private final List<CamionDto> camionesList = new ArrayList<>(DatosDeEjemplo.camiones());

    @Override
    public List<CamionDto> obtenerCamiones() {
        return new ArrayList<>(camionesList);
    }

    @Override
    public CamionDto obtenerCamion(String camionId) {
        return camionesList.stream()
                .filter(camion -> camion.id().equals(camionId))
                .findFirst()
                .orElse(null);
    }

    @Override
    public void crearCamion(CamionForm camionForm) {
        // Asignamos un ID simulado basado en un timestamp o tamaño
        String nuevoId = String.valueOf(System.currentTimeMillis()).substring(8);
        camionesList.add(new CamionDto(
                nuevoId,
                camionForm.getVolumen(),
                camionForm.getAltura(),
                camionForm.getCapacidadDeCarga(),
                camionForm.getPatente()
        ));
    }

    @Override
    public void modificarCamion(String id, CamionForm camionForm) {
        for (int i = 0; i < camionesList.size(); i++) {
            if (camionesList.get(i).id().equals(id)) {
                camionesList.set(i, new CamionDto(
                        id,
                        camionForm.getVolumen(),
                        camionForm.getAltura(),
                        camionForm.getCapacidadDeCarga(),
                        camionForm.getPatente()
                ));
                return;
            }
        }
    }

    @Override
    public void eliminarCamion(String camionId) {
        camionesList.removeIf(camion -> camion.id().equals(camionId));
    }
}

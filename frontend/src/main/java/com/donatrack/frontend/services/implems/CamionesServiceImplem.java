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

    @Override
    public List<CamionDto> obtenerCamiones() {
        return DatosDeEjemplo.camiones();
    }

    @Override
    public CamionDto obtenerCamion(String camionId) {
        return DatosDeEjemplo.camiones().stream()
                .filter(camion -> camion.id().equals(camionId))
                .findFirst()
                .orElse(null);
    }

    @Override
    public void crearCamion(CamionForm camionForm) {
        // Asignamos un ID simulado basado en un timestamp o tamaño
        String nuevoId = String.valueOf(System.currentTimeMillis()).substring(8);
        DatosDeEjemplo.camiones().add(new CamionDto(
                nuevoId,
                camionForm.getVolumen(),
                camionForm.getAltura(),
                camionForm.getCapacidadDeCarga(),
                camionForm.getPatente()
        ));
    }

    @Override
    public void modificarCamion(String id, CamionForm camionForm) {
        List<CamionDto> camionesList = DatosDeEjemplo.camiones();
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
        DatosDeEjemplo.camiones().removeIf(camion -> camion.id().equals(camionId));
    }
}

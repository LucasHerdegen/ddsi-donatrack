package com.donatrack.frontend.services.implems;

import com.donatrack.frontend.dto.vistas.CamionDto;
import com.donatrack.frontend.forms.CamionForm;
import com.donatrack.frontend.services.CamionesService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CamionesServiceImplem implements CamionesService {

    private final List<CamionDto> camiones = new ArrayList<>(List.of(
            new CamionDto("1", 20.5, 3.2, 5000.0, "AB 123 CD"),
            new CamionDto("2", 15.0, 2.8, 3500.0, "EF 456 GH"),
            new CamionDto("3", 30.0, 4.0, 8000.0, "IJ 789 KL"),
            new CamionDto("4", 10.0, 2.5, 2000.0, "MN 012 OP")
    ));

    @Override
    public List<CamionDto> obtenerCamiones() {
        return new ArrayList<>(camiones);
    }

    @Override
    public CamionDto obtenerCamion(String camionId) {
        return camiones.stream()
                .filter(camion -> camion.id().equals(camionId))
                .findFirst()
                .orElse(null);
    }

    @Override
    public void crearCamion(CamionForm camionForm) {
        // Asignamos un ID simulado basado en un timestamp o tamaño
        String nuevoId = String.valueOf(System.currentTimeMillis()).substring(8);
        camiones.add(new CamionDto(
                nuevoId,
                camionForm.getVolumen(),
                camionForm.getAltura(),
                camionForm.getCapacidadDeCarga(),
                camionForm.getPatente()
        ));
    }

    @Override
    public void modificarCamion(String id, CamionForm camionForm) {
        for (int i = 0; i < camiones.size(); i++) {
            if (camiones.get(i).id().equals(id)) {
                camiones.set(i, new CamionDto(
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
        camiones.removeIf(camion -> camion.id().equals(camionId));
    }
}

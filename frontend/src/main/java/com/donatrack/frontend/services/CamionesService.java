package com.donatrack.frontend.services;

import com.donatrack.frontend.dto.vistas.CamionDto;
import com.donatrack.frontend.forms.CamionForm;

import java.util.List;

public interface CamionesService {
    List<CamionDto> obtenerCamiones();
    CamionDto obtenerCamion(String camionId);
    void crearCamion(CamionForm camionForm);
    void modificarCamion(String id, CamionForm camionDto);
    void eliminarCamion(String camionId);
}

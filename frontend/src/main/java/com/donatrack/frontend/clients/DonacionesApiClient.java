package com.donatrack.frontend.clients;

import com.donatrack.frontend.dto.api.DonantePostDto;
import com.donatrack.frontend.dto.api.EntidadBeneficiariaRequestDto;
import com.donatrack.frontend.dto.vistas.DonacionDestacadaDto;
import com.donatrack.frontend.exceptions.BackendNoDisponibleException;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DonacionesApiClient {

  // Etapa B: reemplazar por GET /api/donaciones/segmentadas usando el bean RestClient.
  public List<DonacionDestacadaDto> obtenerEntregadas() {
    throw new BackendNoDisponibleException(
        "La integracion con servicio-donaciones todavia no esta implementada");
  }

  public void crearDonante(DonantePostDto donante) {
    throw new BackendNoDisponibleException(
        "La integracion con servicio-donaciones todavia no esta implementada");
  }

  public void crearEntidadBeneficiaria(EntidadBeneficiariaRequestDto entidad) {
    throw new BackendNoDisponibleException(
        "La integracion con servicio-donaciones todavia no esta implementada");
  }
}

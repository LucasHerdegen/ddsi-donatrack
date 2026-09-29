package com.donatrack.frontend.services;

import com.donatrack.frontend.clients.DonacionesApiClient;
import com.donatrack.frontend.dto.api.DonantePostDto;
import com.donatrack.frontend.dto.api.EntidadBeneficiariaRequestDto;
import com.donatrack.frontend.dto.api.UbicacionDto;
import com.donatrack.frontend.dto.vistas.DonacionDestacadaDto;
import com.donatrack.frontend.dto.vistas.ResultadoDonaciones;
import com.donatrack.frontend.exceptions.BackendNoDisponibleException;
import com.donatrack.frontend.forms.RegistroDonanteJuridicoForm;
import com.donatrack.frontend.forms.RegistroEntidadForm;
import com.donatrack.frontend.forms.RegistroPersonaDonanteForm;
import com.donatrack.frontend.forms.UbicacionForm;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
public class DonacionesService {

  private static final int DIAS_DEL_ULTIMO_MES = 30;
  private static final int MAX_DESTACADAS = 5;

  private final DonacionesApiClient apiClient;

  public DonacionesService(DonacionesApiClient apiClient) {
    this.apiClient = apiClient;
  }

  public ResultadoDonaciones destacadasDelUltimoMes() {
    try {
      return new ResultadoDonaciones(destacar(apiClient.obtenerEntregadas()), false);
    } catch (BackendNoDisponibleException e) {
      return new ResultadoDonaciones(destacar(DatosDeEjemplo.destacadas()), true);
    }
  }

  public void registrarPersonaDonante(RegistroPersonaDonanteForm form) {
    DonantePostDto donante = new DonantePostDto(
        "PERSONA",
        null,
        null,
        form.getNombre(),
        form.getApellido(),
        form.getFechaNacimiento().atStartOfDay(),
        form.getDocumento(),
        form.getGenero(),
        ubicacionDe(form.getUbicacion()));

    crear(donante);
  }

  public void registrarDonanteJuridico(RegistroDonanteJuridicoForm form) {
    DonantePostDto donante = new DonantePostDto(
        form.getTipoOrganizacion().name(),
        form.getRazonSocial(),
        form.getRubro(),
        form.getNombreRepresentante(),
        form.getApellidoRepresentante(),
        null,
        null,
        null,
        ubicacionDe(form.getUbicacion()));

    crear(donante);
  }

  public void registrarEntidadBeneficiaria(RegistroEntidadForm form) {
    EntidadBeneficiariaRequestDto entidad = new EntidadBeneficiariaRequestDto(
        form.getRazonSocial(),
        ubicacionDe(form.getUbicacion()));

    try {
      this.apiClient.crearEntidadBeneficiaria(entidad);
    } catch (BackendNoDisponibleException e) {
      // El registro queda simulado hasta que servicio-donaciones este disponible.
    }
  }

  private void crear(DonantePostDto donante) {
    try {
      this.apiClient.crearDonante(donante);
    } catch (BackendNoDisponibleException e) {
      // El registro queda simulado hasta que servicio-donaciones este disponible.
    }
  }

  private UbicacionDto ubicacionDe(UbicacionForm form) {
    return new UbicacionDto(form.getLatitud(), form.getLongitud(), form.getBarrio());
  }

  private List<DonacionDestacadaDto> destacar(List<DonacionDestacadaDto> entregadas) {
    return delUltimoMes(entregadas).stream()
        .sorted(Comparator.comparing(DonacionDestacadaDto::fechaEntrega).reversed())
        .limit(MAX_DESTACADAS)
        .toList();
  }

  // Provisorio: este filtro es dominio y le corresponde a servicio-donaciones.
  // Se borra cuando GET /api/donaciones/segmentadas acepte ?entregadasDesde=
  private List<DonacionDestacadaDto> delUltimoMes(List<DonacionDestacadaDto> entregadas) {
    LocalDate desde = LocalDate.now().minusDays(DIAS_DEL_ULTIMO_MES);

    return entregadas.stream()
        .filter(donacion -> donacion.fechaEntrega() != null)
        .filter(donacion -> !donacion.fechaEntrega().isBefore(desde))
        .toList();
  }
}

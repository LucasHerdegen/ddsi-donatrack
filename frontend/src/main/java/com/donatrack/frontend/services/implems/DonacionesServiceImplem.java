package com.donatrack.frontend.services.implems;

import com.donatrack.frontend.clients.DonacionesApiClient;
import com.donatrack.frontend.dto.api.DonantePostDto;
import com.donatrack.frontend.dto.api.EntidadBeneficiariaRequestDto;
import com.donatrack.frontend.dto.api.UbicacionDto;
import com.donatrack.frontend.dto.vistas.CategoriaDto;
import com.donatrack.frontend.dto.vistas.DonacionDestacadaDto;
import com.donatrack.frontend.dto.vistas.DonacionFiltroDto;
import com.donatrack.frontend.dto.vistas.EstadoDto;
import com.donatrack.frontend.dto.vistas.MarcadorDto;
import com.donatrack.frontend.dto.vistas.ResultadoDonaciones;
import com.donatrack.frontend.dto.vistas.ResultadoLanding;
import com.donatrack.frontend.dto.vistas.ResultadoMarcadores;
import com.donatrack.frontend.dto.vistas.SubcategoriaDto;
import com.donatrack.frontend.exceptions.BackendNoDisponibleException;
import com.donatrack.frontend.forms.RegistroDonanteJuridicoForm;
import com.donatrack.frontend.forms.RegistroEntidadForm;
import com.donatrack.frontend.forms.RegistroPersonaDonanteForm;
import com.donatrack.frontend.forms.UbicacionForm;
import com.donatrack.frontend.services.DonacionesService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import com.donatrack.frontend.mocks.DatosDeEjemplo;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DonacionesServiceImplem implements DonacionesService {

  private static final int DIAS_DEL_ULTIMO_MES = 30;
  private static final int MAX_DESTACADAS = 5;
  private static final int FOTOS_EN_LA_GRILLA = 3;

  private final DonacionesApiClient apiClient;

  public DonacionesServiceImplem(DonacionesApiClient apiClient) {
    this.apiClient = apiClient;
  }

  public List<EstadoDto> obtenerEstados() {
    return DatosDeEjemplo.estados();
  }

  public List<CategoriaDto> obtenerCategorias() {
    return DatosDeEjemplo.categorias();
  }

  public List<SubcategoriaDto> obtenerSubcategorias(Long categoriaId) {
    return DatosDeEjemplo.subcategorias().stream()
        .filter(sub -> sub.categoriaId().equals(categoriaId))
        .toList();
  }

  public List<SubcategoriaDto> obtenerTodasSubcategorias() {
    return DatosDeEjemplo.subcategorias();
  }

  public List<DonacionFiltroDto> obtenerDonacionesFiltradas(Long estadoId, Long categoriaId, List<Long> subcategoriaIds) {
    return DatosDeEjemplo.donacionesEnCurso().stream()
        .filter(d -> estadoId == null || d.estado().id().equals(estadoId))
        .toList();
  }

  public ResultadoLanding landing() {
    ResultadoDonaciones entregadas = entregadas();
    List<DonacionDestacadaDto> destacadas = destacar(entregadas.donaciones());

    return new ResultadoLanding(
        destacadas,
        fotos(destacadas),
        agruparPorEntidad(entregadas.donaciones()),
        entregadas.datosDeEjemplo());
  }

  public ResultadoMarcadores marcadores() {
    ResultadoDonaciones entregadas = entregadas();

    return new ResultadoMarcadores(agruparPorEntidad(entregadas.donaciones()),
        entregadas.datosDeEjemplo());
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
      simular();
    }
  }

  private ResultadoDonaciones entregadas() {
    try {
      return new ResultadoDonaciones(this.apiClient.obtenerEntregadas(), false);
    } catch (BackendNoDisponibleException e) {
      return new ResultadoDonaciones(DatosDeEjemplo.entregadas(), true);
    }
  }

  private List<DonacionDestacadaDto> fotos(List<DonacionDestacadaDto> destacadas) {
    return destacadas.stream()
        .filter(DonacionDestacadaDto::tieneFoto)
        .limit(FOTOS_EN_LA_GRILLA)
        .toList();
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

  private List<MarcadorDto> agruparPorEntidad(List<DonacionDestacadaDto> entregadas) {
    Map<String, List<DonacionDestacadaDto>> porEntidad = entregadas.stream()
        .filter(DonacionDestacadaDto::tieneUbicacion)
        .collect(Collectors.groupingBy(DonacionDestacadaDto::entidad, LinkedHashMap::new,
            Collectors.toList()));

    return porEntidad.entrySet().stream()
        .map(entrada -> {
          List<DonacionDestacadaDto> donaciones = entrada.getValue().stream()
              .sorted(Comparator.comparing(DonacionDestacadaDto::fechaEntrega).reversed())
              .toList();

          return new MarcadorDto(
              entrada.getKey(),
              donaciones.get(0).latitud(),
              donaciones.get(0).longitud(),
              donaciones);
        })
        .toList();
  }

  private void crear(DonantePostDto donante) {
    try {
      this.apiClient.crearDonante(donante);
    } catch (BackendNoDisponibleException e) {
      simular();
    }
  }

  private void simular() {
    // El alta queda simulada hasta que servicio-donaciones este disponible.
  }

  private UbicacionDto ubicacionDe(UbicacionForm form) {
    return new UbicacionDto(form.getLatitud(), form.getLongitud(), form.getBarrio());
  }
}

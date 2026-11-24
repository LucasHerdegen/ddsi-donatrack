package com.donatrack.frontend.services.implems;

import com.donatrack.frontend.dto.api.categorias.SubcategoriaApiDto;
import com.donatrack.frontend.dto.api.donaciones.EntidadBeneficiariaDto;
import com.donatrack.frontend.dto.api.donaciones.NecesidadMaterialRequestDto;
import com.donatrack.frontend.dto.api.logistica.SeguimientoApiResponse;
import com.donatrack.frontend.dto.vistas.CategoriaDto;
import com.donatrack.frontend.dto.vistas.CoordenadasDto;
import com.donatrack.frontend.dto.vistas.DonacionesAsignadasDto;
import com.donatrack.frontend.dto.vistas.FotosEntidadesDto;
import com.donatrack.frontend.dto.vistas.NecesidadDto;
import com.donatrack.frontend.dto.vistas.NotificacionDto;
import com.donatrack.frontend.dto.vistas.SubcategoriaDto;
import com.donatrack.frontend.services.EntidadesBeneficiariasService;
import com.donatrack.frontend.services.GraphQLDonacionesService;
import com.donatrack.frontend.services.NotificacionesService;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.multipart.MultipartFile;

@Service
public class EntidadesBeneficiariasServiceImplem implements EntidadesBeneficiariasService {

  private static final Logger log =
      LoggerFactory.getLogger(EntidadesBeneficiariasServiceImplem.class);
  private static final int MAX_FOTOS_CONFIRMACION = 10;
  private static final long MAX_FOTO_BYTES = 5L * 1024L * 1024L;
  private static final Set<String> MIMES_IMAGEN_PERMITIDOS =
      Set.of("image/png", "image/jpeg", "image/jpg", "image/webp");
  private static final ParameterizedTypeReference<List<NecesidadDto>> TIPO_LISTA_NECESIDADES =
      new ParameterizedTypeReference<>() {};
  private static final ParameterizedTypeReference<List<DonacionesAsignadasDto>>
      TIPO_LISTA_DONACIONES = new ParameterizedTypeReference<>() {};

  private final RestClient restClient;
  private final NotificacionesService notificacionesService;
  private final GraphQLDonacionesService graphQLDonacionesService;

  public EntidadesBeneficiariasServiceImplem(
      RestClient restClient,
      NotificacionesService notificacionesService) {
    this(restClient, notificacionesService, null);
  }

  @Autowired
  public EntidadesBeneficiariasServiceImplem(
      RestClient restClient,
      NotificacionesService notificacionesService,
      GraphQLDonacionesService graphQLDonacionesService) {
    this.restClient = restClient;
    this.notificacionesService = notificacionesService;
    this.graphQLDonacionesService = graphQLDonacionesService;
  }

  @Override
  public List<NecesidadDto> obtenerNecesidades(Long id) {
    if (graphQLDonacionesService != null) {
      try {
        List<NecesidadDto> necesidades =
            graphQLDonacionesService.obtenerNecesidadesPorEntidad(id, null, null);
        if (necesidades != null && !necesidades.isEmpty()) {
          return necesidades;
        }
      } catch (Exception ex) {
        log.warn(
            "No se pudieron obtener las necesidades de la entidad {} vía GraphQL, intentando REST",
            id,
            ex);
      }
    }

    try {
      List<NecesidadDto> necesidades = restClient.get()
          .uri("/api/entidades-beneficiarias/{idEntidad}/necesidades", id)
          .retrieve()
          .body(TIPO_LISTA_NECESIDADES);
      return necesidades != null ? necesidades : List.of();
    } catch (RestClientException ex) {
      log.warn("No se pudieron obtener las necesidades de la entidad {} vía REST", id, ex);
      return List.of();
    }
  }

  @Override
  public void eliminarNecesidad(Long idNecesidad, Long idEntidad) {
    // Endpoint de baja pendiente en servicio-donaciones
  }

  @Override
  public void crearNecesidad(NecesidadMaterialRequestDto dto, Long idEntidad) {
    restClient.post()
        .uri("/api/entidades-beneficiarias/{idEntidad}/necesidades/nueva", idEntidad)
        .contentType(MediaType.APPLICATION_JSON)
        .body(dto)
        .retrieve()
        .toBodilessEntity();
  }

  @Override
  public List<DonacionesAsignadasDto> obtenerDonaciones(Long idEntidad) {
    try {
      List<DonacionesAsignadasDto> donaciones = restClient.get()
          .uri("/api/entidades-beneficiarias/{idEntidad}/donaciones", idEntidad)
          .retrieve()
          .body(TIPO_LISTA_DONACIONES);
      return donaciones != null ? donaciones : List.of();
    } catch (RestClientException ex) {
      log.warn("No se pudieron obtener las donaciones asignadas de la entidad {}", idEntidad, ex);
      return List.of();
    }
  }

  @Override
  public void confirmacionDeDonacion(Long idDonacion, MultipartFile[] fotos) {
    List<String> listFotos = new ArrayList<>();

    if (fotos != null) {
      for (MultipartFile foto : fotos) {
        if (foto == null || foto.isEmpty()) {
          continue;
        }
        if (listFotos.size() >= MAX_FOTOS_CONFIRMACION) {
          throw new IllegalArgumentException(
              "Podés adjuntar como máximo " + MAX_FOTOS_CONFIRMACION + " fotos por entrega.");
        }
        listFotos.add(codificarFotoValida(foto));
      }
    }

    if (listFotos.isEmpty()) {
      throw new IllegalArgumentException(
          "Debés adjuntar al menos una foto válida para confirmar la recepción.");
    }

    FotosEntidadesDto dto = new FotosEntidadesDto(listFotos);

    restClient.post()
        .uri("/api/entregas/{idEntrega}/fotos", idDonacion)
        .contentType(MediaType.APPLICATION_JSON)
        .body(dto)
        .retrieve()
        .toBodilessEntity();
  }

  @Override
  public void reportarInconveniente(Long idDonacion, String motivo) {
    if (motivo == null || motivo.isBlank()) {
      throw new IllegalArgumentException("Describí el motivo del inconveniente.");
    }
    restClient.post()
        .uri("/api/entregas/{idEntrega}/falla", idDonacion)
        .contentType(MediaType.APPLICATION_JSON)
        .body(Map.of("motivo", motivo.trim()))
        .retrieve()
        .toBodilessEntity();
  }

  private String codificarFotoValida(MultipartFile foto) {
    if (foto.getSize() > MAX_FOTO_BYTES) {
      throw new IllegalArgumentException("Cada imagen debe pesar como máximo 5 MB.");
    }
    String rawContentType = foto.getContentType();
    String mimeNormalizado = rawContentType == null
        ? ""
        : rawContentType.trim().toLowerCase(Locale.ROOT);
    if (!MIMES_IMAGEN_PERMITIDOS.contains(mimeNormalizado)) {
      throw new IllegalArgumentException(
          "Solo se permiten imágenes en formato PNG, JPG, JPEG o WebP.");
    }

    byte[] bytes;
    try {
      bytes = foto.getBytes();
    } catch (IOException e) {
      throw new RuntimeException("Error al procesar las fotos de la donación", e);
    }

    if (bytes.length == 0 || !esImagenSoportada(bytes)) {
      throw new IllegalArgumentException(
          "El archivo seleccionado no es una imagen válida (PNG, JPG, JPEG o WebP).");
    }

    String mimeDataUri = "image/jpg".equals(mimeNormalizado) ? "image/jpeg" : mimeNormalizado;
    String base64 = Base64.getEncoder().encodeToString(bytes);
    return "data:" + mimeDataUri + ";base64," + base64;
  }

  private boolean esImagenSoportada(byte[] bytes) {
    boolean esPng = bytes.length >= 4
        && (bytes[0] & 0xFF) == 0x89
        && bytes[1] == 0x50
        && bytes[2] == 0x4E
        && bytes[3] == 0x47;
    boolean esJpeg = bytes.length >= 3
        && (bytes[0] & 0xFF) == 0xFF
        && (bytes[1] & 0xFF) == 0xD8
        && (bytes[2] & 0xFF) == 0xFF;
    boolean esWebp = bytes.length >= 12
        && bytes[0] == 'R'
        && bytes[1] == 'I'
        && bytes[2] == 'F'
        && bytes[3] == 'F'
        && bytes[8] == 'W'
        && bytes[9] == 'E'
        && bytes[10] == 'B'
        && bytes[11] == 'P';
    return esPng || esJpeg || esWebp;
  }

  @Override
  public void editarNecesidad(NecesidadDto necesidad, Long idEntidad) {
    // Edición completa pendiente en servicio-donaciones
  }

  @Override
  public void aumentarCantidadNecesidad(Long idNecesidad, Long idEntidad, int nuevaCantidad) {
    Map<String, Integer> body = new HashMap<>();
    body.put("cantidadSolicitada", nuevaCantidad);
    restClient.patch()
        .uri(
            "/api/entidades-beneficiarias/{idEntidad}/necesidades/{idNecesidad}/aumentar-cantidad",
            idEntidad,
            idNecesidad)
        .contentType(MediaType.APPLICATION_JSON)
        .body(body)
        .retrieve()
        .toBodilessEntity();
  }

  @Override
  public List<NotificacionDto> obtenerNotificaciones(Long idUsuario) {
    return notificacionesService.obtenerNotificaciones(idUsuario);
  }

  @Override
  public void marcarNotificacionComoLeida(Long idNotificacion) {
    notificacionesService.marcarComoLeida(idNotificacion);
  }

  @Override
  public void marcarTodasNotificacionesComoLeidas(Long idUsuario) {
    notificacionesService.marcarTodasComoLeidas(idUsuario);
  }

  @Override
  public EntidadBeneficiariaDto obtenerEntidad(Long id) {
    try {
      return restClient.get()
          .uri("/api/entidades-beneficiarias/{id}", id)
          .retrieve()
          .body(EntidadBeneficiariaDto.class);
    } catch (RestClientException ex) {
      log.warn("No se pudo obtener la entidad {}", id, ex);
      return null;
    }
  }

  @Override
  public List<CoordenadasDto> obternerCoordenadas(Long idEntidad) {
    return obtenerDonaciones(idEntidad).stream()
        .filter(donacion -> donacion.estado() != null
            && ("EN_TRASLADO".equalsIgnoreCase(donacion.estado())
                || "En traslado".equalsIgnoreCase(donacion.estado())))
        .map(donacion -> obtenerCoordenadas(donacion.id()))
        .filter(Objects::nonNull)
        .toList();
  }

  private CoordenadasDto obtenerCoordenadas(Long idEntrega) {
    try {
      SeguimientoApiResponse seguimiento = restClient.get()
          .uri("/api/telemetria/seguimiento/{idEntrega}", idEntrega)
          .retrieve()
          .body(SeguimientoApiResponse.class);
      if (seguimiento == null) {
        return null;
      }
      LocalDateTime ultimaActualizacion = seguimiento.ultimaActualizacion() == null
          ? null
          : LocalDateTime.parse(seguimiento.ultimaActualizacion());
      return new CoordenadasDto(
          seguimiento.entregaId(),
          seguimiento.latitud(),
          seguimiento.longitud(),
          seguimiento.patente(),
          ultimaActualizacion);
    } catch (RestClientException ex) {
      log.warn("No se pudo obtener el seguimiento de la entrega {}", idEntrega, ex);
      return null;
    }
  }

  @Override
  public List<SubcategoriaDto> obtenerSubcategorias() {
    List<SubcategoriaApiDto> subcategorias = consultarSubcategorias("/api/subcategorias");
    if (subcategorias.isEmpty()) {
      subcategorias = consultarSubcategorias("/api/categorias/subcategorias");
    }
    if (subcategorias.isEmpty()) {
      return List.of();
    }
    return subcategorias.stream()
        .map(s -> new SubcategoriaDto(
            s.id(),
            s.nombre(),
            s.categoria() != null
                ? new CategoriaDto(s.categoria().id(), s.categoria().nombre())
                : null,
            s.unidadMedida()))
        .sorted(Comparator
            .comparing((SubcategoriaDto s) ->
                s.categoriaNombre() != null ? s.categoriaNombre() : "")
            .thenComparing(SubcategoriaDto::nombre))
        .toList();
  }

  private List<SubcategoriaApiDto> consultarSubcategorias(String ruta) {
    try {
      SubcategoriaApiDto[] body = restClient.get()
          .uri(ruta)
          .retrieve()
          .body(SubcategoriaApiDto[].class);
      return body != null ? List.of(body) : List.of();
    } catch (RestClientException ex) {
      log.warn("Error consultando subcategorías en {}: {}", ruta, ex.getMessage());
      return List.of();
    }
  }

  @Override
  public Long obtenerIdSubcategoria(String nombre) {
    if (nombre == null || nombre.isBlank()) {
      return null;
    }
    return obtenerSubcategorias().stream()
        .filter(s -> s.nombre() != null && s.nombre().equalsIgnoreCase(nombre.trim()))
        .map(SubcategoriaDto::id)
        .findFirst()
        .orElse(null);
  }
}

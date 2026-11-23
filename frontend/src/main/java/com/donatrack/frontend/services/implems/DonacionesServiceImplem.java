package com.donatrack.frontend.services.implems;

import com.donatrack.frontend.dto.api.categorias.SubcategoriaApiDto;
import com.donatrack.frontend.dto.api.donaciones.BienDto;
import com.donatrack.frontend.dto.api.donaciones.DonacionSegmentadaDto;
import com.donatrack.frontend.dto.api.donaciones.DonantePostDto;
import com.donatrack.frontend.dto.api.donaciones.EntidadBeneficiariaDto;
import com.donatrack.frontend.dto.api.donaciones.EntidadBeneficiariaRequestDto;
import com.donatrack.frontend.dto.api.donaciones.PaginaDeDonaciones;
import com.donatrack.frontend.dto.api.donaciones.RegistroEstadoDto;
import com.donatrack.frontend.dto.api.donaciones.UbicacionDto;
import com.donatrack.frontend.dto.api.logistica.SeguimientoApiResponse;
import com.donatrack.frontend.dto.vistas.CategoriaDto;
import com.donatrack.frontend.dto.vistas.DonacionDestacadaDto;
import com.donatrack.frontend.dto.vistas.DonacionFiltroDto;
import com.donatrack.frontend.dto.vistas.EstadoDto;
import com.donatrack.frontend.dto.vistas.MarcadorDto;
import com.donatrack.frontend.dto.vistas.PaginaDonacionesFiltradasDto;
import com.donatrack.frontend.dto.vistas.ResultadoDonaciones;
import com.donatrack.frontend.dto.vistas.ResultadoLanding;
import com.donatrack.frontend.dto.vistas.ResultadoMarcadores;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.dto.vistas.SubcategoriaDto;
import com.donatrack.frontend.dto.vistas.UbicacionCamionDto;
import com.donatrack.frontend.exceptions.BackendNoDisponibleException;
import com.donatrack.frontend.exceptions.PerfilNoCompletadoException;
import com.donatrack.frontend.forms.RegistroDonanteJuridicoForm;
import com.donatrack.frontend.forms.RegistroEntidadForm;
import com.donatrack.frontend.forms.RegistroPersonaDonanteForm;
import com.donatrack.frontend.forms.UbicacionForm;
import com.donatrack.frontend.mocks.DatosDeEjemplo;
import com.donatrack.frontend.services.DonacionesService;
import com.donatrack.frontend.services.GraphQLDonacionesService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class DonacionesServiceImplem implements DonacionesService {

  private static final Logger log = LoggerFactory.getLogger(DonacionesServiceImplem.class);

  private static final String RUTA_SEGMENTADAS = "/api/donaciones/segmentadas";
  private static final String RUTA_DONANTES = "/api/donantes";
  private static final String RUTA_ENTIDADES = "/api/entidades-beneficiarias";
  private static final String ESTADO_ENTREGADA = "ENTREGADA";
  private static final int PRIMERA_PAGINA = 1;
  private static final int TOPE_POR_PAGINA = 200;
  private static final int TAMANO_MIS_DONACIONES_DEFECTO = 10;
  private static final Set<Integer> TAMANOS_PERMITIDOS_MIS_DONACIONES = Set.of(10, 20, 50);
  private static final int MAX_DESTACADAS = 5;
  private static final int FOTOS_EN_LA_GRILLA = 3;

  private static final String SESION_RECHAZADA =
      "Tu sesión no fue aceptada por el servicio de donaciones. "
          + "Volvé a iniciar sesión y completá tu perfil desde ahí.";
  private static final String PERFIL_TODAVIA_NO_EXISTE =
      "Tu cuenta se creó, pero todavía no pudimos guardar tus datos. "
          + "Esperá unos segundos y probá de nuevo.";
  private static final String NO_SE_PUDO_COMPLETAR =
      "No pudimos guardar tus datos en este momento. Tu cuenta ya existe: "
          + "probá de nuevo en unos minutos.";

  private final RestClient restClient;
  private final GraphQLDonacionesService graphQLDonacionesService;

  public DonacionesServiceImplem(RestClient restClient, GraphQLDonacionesService graphQLDonacionesService) {
    this.restClient = restClient;
    this.graphQLDonacionesService = graphQLDonacionesService;
  }

  public List<EstadoDto> obtenerEstados() {
    return List.of(
        new EstadoDto(1L, "En depósito"),
        new EstadoDto(2L, "Asignación realizada"),
        new EstadoDto(3L, "Lista para entregar"),
        new EstadoDto(4L, "En traslado"),
        new EstadoDto(5L, "Entregada"),
        new EstadoDto(6L, "Vencida"),
        new EstadoDto(7L, "Entrega fallida")
    );
  }

  public List<CategoriaDto> obtenerCategorias() {
    try {
      CategoriaDto[] categorias = this.restClient.get()
          .uri("/api/categorias")
          .retrieve()
          .body(CategoriaDto[].class);
      return categorias != null ? List.of(categorias) : List.of();
    } catch (RestClientException e) {
      return List.of();
    }
  }

  public List<SubcategoriaDto> obtenerSubcategorias(Long categoriaId) {
    try {
      SubcategoriaApiDto[] subcategorias = this.restClient.get()
          .uri("/api/categorias/" + categoriaId + "/subcategorias")
          .retrieve()
          .body(SubcategoriaApiDto[].class);
      return subcategorias != null ? Arrays.stream(subcategorias)
          .map(s -> new SubcategoriaDto(
              s.id(),
              s.nombre(),
              s.categoria() != null
                  ? new CategoriaDto(s.categoria().id(), s.categoria().nombre())
                  : new CategoriaDto(categoriaId, null),
              s.unidadMedida()))
          .sorted(Comparator.comparing(SubcategoriaDto::nombre))
          .toList() : List.of();
    } catch (RestClientException e) {
      return List.of();
    }
  }

  public List<SubcategoriaDto> obtenerTodasSubcategorias() {
    try {
      SubcategoriaApiDto[] subcategorias = this.restClient.get()
          .uri("/api/categorias/subcategorias")
          .retrieve()
          .body(SubcategoriaApiDto[].class);
      return subcategorias != null ? Arrays.stream(subcategorias)
          .map(s -> new SubcategoriaDto(
              s.id(),
              s.nombre(),
              s.categoria() != null
                  ? new CategoriaDto(s.categoria().id(), s.categoria().nombre())
                  : null,
              s.unidadMedida()))
          .sorted(Comparator.comparing(
                  (SubcategoriaDto s) -> s.categoriaNombre() != null ? s.categoriaNombre() : "")
              .thenComparing(SubcategoriaDto::nombre))
          .toList() : List.of();
    } catch (RestClientException e) {
      try {
        SubcategoriaApiDto[] subcategorias = this.restClient.get()
            .uri("/api/subcategorias")
            .retrieve()
            .body(SubcategoriaApiDto[].class);
        return subcategorias != null ? Arrays.stream(subcategorias)
            .map(s -> new SubcategoriaDto(
                s.id(),
                s.nombre(),
                s.categoria() != null
                    ? new CategoriaDto(s.categoria().id(), s.categoria().nombre())
                    : null,
                s.unidadMedida()))
            .sorted(Comparator.comparing(
                    (SubcategoriaDto s) -> s.categoriaNombre() != null ? s.categoriaNombre() : "")
                .thenComparing(SubcategoriaDto::nombre))
            .toList() : List.of();
      } catch (RestClientException ex) {
        return List.of();
      }
    }
  }

  @Override
  public List<DonacionFiltroDto> obtenerDonacionesFiltradas(Long estadoId, Long categoriaId, List<Long> subcategoriaIds, SesionUsuario sesion) {
    return obtenerDonacionesFiltradasPaginadas(
        estadoId,
        categoriaId,
        subcategoriaIds,
        PRIMERA_PAGINA,
        TAMANO_MIS_DONACIONES_DEFECTO,
        sesion
    ).donaciones();
  }

  @Override
  public PaginaDonacionesFiltradasDto obtenerDonacionesFiltradasPaginadas(
      Long estadoId,
      Long categoriaId,
      List<Long> subcategoriaIds,
      int page,
      int size,
      SesionUsuario sesion) {

    int tamanoValido = TAMANOS_PERMITIDOS_MIS_DONACIONES.contains(size) ? size : TAMANO_MIS_DONACIONES_DEFECTO;
    int paginaValida = page < 1 ? PRIMERA_PAGINA : page;

    if (sesion == null) {
      return new PaginaDonacionesFiltradasDto(List.of(), PRIMERA_PAGINA, 1, 0L, tamanoValido);
    }

    String backendEstado = null;
    if (estadoId != null) {
      backendEstado = switch (estadoId.intValue()) {
        case 1 -> "EN_DEPOSITO";
        case 2 -> "ASIGNACION_REALIZADA";
        case 3 -> "LISTA_PARA_ENTREGAR";
        case 4 -> "EN_TRASLADO";
        case 5 -> "ENTREGADA";
        case 6 -> "VENCIDA";
        case 7 -> "ENTREGA_FALLIDA";
        default -> null;
      };
    }

    String finalEstadoNombre = backendEstado;

    try {
      PaginaDeDonaciones pagina = consultarPaginaSegmentadas(
          sesion, paginaValida, tamanoValido, finalEstadoNombre, categoriaId, subcategoriaIds);

      if (pagina == null || pagina.content() == null) {
        return new PaginaDonacionesFiltradasDto(List.of(), PRIMERA_PAGINA, 1, 0L, tamanoValido);
      }

      int totalPages = pagina.obtenerTotalPages(tamanoValido);
      long totalElements = pagina.obtenerTotalElements();

      if (paginaValida > totalPages && totalPages >= 1) {
        paginaValida = totalPages;
        if (totalElements > 0) {
          pagina = consultarPaginaSegmentadas(
              sesion, paginaValida, tamanoValido, finalEstadoNombre, categoriaId, subcategoriaIds);
          if (pagina == null || pagina.content() == null) {
            return new PaginaDonacionesFiltradasDto(List.of(), paginaValida, totalPages, totalElements, tamanoValido);
          }
        }
      }

      List<DonacionFiltroDto> donacionesMapeadas = pagina.content().stream()
          .map(donacion -> mapearDonacionConTelemetria(donacion, sesion))
          .toList();

      return new PaginaDonacionesFiltradasDto(
          donacionesMapeadas,
          paginaValida,
          totalPages,
          totalElements,
          tamanoValido
      );

    } catch (Exception e) {
      log.warn("Error al consultar donaciones del donante {}: {}", sesion.id(), e.getMessage(), e);
      return new PaginaDonacionesFiltradasDto(List.of(), PRIMERA_PAGINA, 1, 0L, tamanoValido);
    }
  }

  private PaginaDeDonaciones consultarPaginaSegmentadas(
      SesionUsuario sesion,
      int page,
      int size,
      String estadoNombre,
      Long categoriaId,
      List<Long> subcategoriaIds) {

    // 1. Intentar vía GraphQL
    try {
      Page<DonacionSegmentadaDto> graphQLPage = graphQLDonacionesService.obtenerDonacionesSegmentadas(
          estadoNombre,
          sesion.id(),
          null,
          null,
          categoriaId,
          subcategoriaIds,
          page,
          size
      );

      if (graphQLPage != null) {
        return new PaginaDeDonaciones(
            graphQLPage.getContent(),
            graphQLPage.getTotalPages(),
            graphQLPage.getTotalElements(),
            graphQLPage.getNumber() + 1,
            graphQLPage.getSize(),
            new PaginaDeDonaciones.MetadatosPagina(
                graphQLPage.getTotalPages(),
                graphQLPage.getTotalElements(),
                graphQLPage.getNumber() + 1,
                graphQLPage.getSize()
            )
        );
      }
    } catch (Exception ex) {
      log.warn("Error consultando donaciones vía GraphQL para donante {}, usando REST como fallback: {}",
          sesion.id(), ex.getMessage());
    }

    // 2. Fallback a REST
    return this.restClient.get()
        .uri(builder -> {
          var uriBuilder = builder.path(RUTA_SEGMENTADAS)
              .queryParam("donanteId", sesion.id())
              .queryParam("page", page)
              .queryParam("size", size);
          if (estadoNombre != null) {
            uriBuilder.queryParam("estado", estadoNombre);
          }
          if (categoriaId != null) {
            uriBuilder.queryParam("categoriaId", categoriaId);
          }
          if (subcategoriaIds != null && !subcategoriaIds.isEmpty()) {
            uriBuilder.queryParam("subcategoriaIds", subcategoriaIds.toArray());
          }
          return uriBuilder.build();
        })
        .header(HttpHeaders.AUTHORIZATION, autorizacion(sesion))
        .retrieve()
        .body(PaginaDeDonaciones.class);
  }

  private DonacionFiltroDto mapearDonacionConTelemetria(DonacionSegmentadaDto donacion, SesionUsuario sesion) {
    UbicacionCamionDto camionDto = null;
    if ("EN_TRASLADO".equalsIgnoreCase(donacion.estado()) || "LISTA_PARA_ENTREGAR".equalsIgnoreCase(donacion.estado())) {
      try {
        SeguimientoApiResponse seguimiento = restClient.get()
            .uri("/api/telemetria/seguimiento/" + donacion.id())
            .header(HttpHeaders.AUTHORIZATION, autorizacion(sesion))
            .retrieve()
            .body(SeguimientoApiResponse.class);

        if (seguimiento != null
            && ((seguimiento.latitud() != null && seguimiento.longitud() != null)
                || seguimiento.camionId() != null
                || seguimiento.patente() != null)) {
          camionDto = new UbicacionCamionDto(
              seguimiento.camionId(),
              seguimiento.patente(),
              seguimiento.latitud(),
              seguimiento.longitud());
        }
      } catch (RestClientException e) {
        // Silently ignore if no tracking info is available
      }
    }
    List<RegistroEstadoDto> historialMostrable = donacion.historialEstados().stream()
        .filter(Objects::nonNull)
        .map(registro -> new RegistroEstadoDto(
            nombreEstadoMostrable(registro.nombre()),
            registro.fecha()))
        .toList();

    return new DonacionFiltroDto(
        donacion.id(),
        new EstadoDto(obtenerIdEstado(donacion.estado()), nombreEstadoMostrable(donacion.estado())),
        camionDto,
        donacion.descripcion(),
        donacion.fechaIngreso(),
        donacion.cantidadItems(),
        donacion.subcategoria(),
        donacion.entidadBeneficiaria(),
        donacion.bienes(),
        historialMostrable,
        donacion.fotos(),
        donacion.justificacion()
    );
  }

  private Long obtenerIdEstado(String estadoNombre) {
      if (estadoNombre == null) return 1L;
      return switch (estadoNombre.toUpperCase(Locale.ROOT)) {
          case "EN_DEPOSITO" -> 1L;
          case "ASIGNACION_REALIZADA" -> 2L;
          case "LISTA_PARA_ENTREGAR" -> 3L;
          case "EN_TRASLADO" -> 4L;
          case "ENTREGADA" -> 5L;
          case "VENCIDA" -> 6L;
          case "ENTREGA_FALLIDA" -> 7L;
          default -> 1L;
      };
  }

  private String nombreEstadoMostrable(String estadoNombre) {
      if (estadoNombre == null) return "Desconocido";
      return switch (estadoNombre.toUpperCase(Locale.ROOT)) {
          case "EN_DEPOSITO" -> "En depósito";
          case "ASIGNACION_REALIZADA" -> "Asignación realizada";
          case "LISTA_PARA_ENTREGAR" -> "Lista para entregar";
          case "EN_TRASLADO" -> "En traslado";
          case "ENTREGADA" -> "Entregada";
          case "VENCIDA" -> "Vencida";
          case "ENTREGA_FALLIDA" -> "Entrega fallida";
          default -> estadoNombre;
      };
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
    ResultadoDonaciones entregadas = todasLasEntregadas();

    return new ResultadoMarcadores(agruparPorEntidad(entregadas.donaciones()),
        entregadas.datosDeEjemplo());
  }

  public void registrarPersonaDonante(RegistroPersonaDonanteForm form, SesionUsuario sesion) {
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

    completarPerfil(donante, sesion);
  }

  public void registrarDonanteJuridico(RegistroDonanteJuridicoForm form, SesionUsuario sesion) {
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

    completarPerfil(donante, sesion);
  }

  public void registrarEntidadBeneficiaria(RegistroEntidadForm form, SesionUsuario sesion) {
    EntidadBeneficiariaRequestDto entidad = new EntidadBeneficiariaRequestDto(
        sesion.id(),
        form.getRazonSocial(),
        ubicacionDe(form.getUbicacion()));

    try {
      this.restClient.post()
          .uri(RUTA_ENTIDADES)
          .header(HttpHeaders.AUTHORIZATION, autorizacion(sesion))
          .contentType(MediaType.APPLICATION_JSON)
          .body(entidad)
          .retrieve()
          .toBodilessEntity();
    } catch (HttpClientErrorException.Unauthorized e) {
      throw new PerfilNoCompletadoException(SESION_RECHAZADA);
    } catch (RestClientException e) {
      throw new PerfilNoCompletadoException(NO_SE_PUDO_COMPLETAR);
    }
  }

  private ResultadoDonaciones entregadas() {
    LocalDate mesAnterior = LocalDate.now().minusMonths(1);

    try {
      return new ResultadoDonaciones(
          pedirEntregadas(mesAnterior.getYear(), mesAnterior.getMonthValue()), false);
    } catch (BackendNoDisponibleException e) {
      return new ResultadoDonaciones(DatosDeEjemplo.entregadas(), true);
    }
  }

  private ResultadoDonaciones todasLasEntregadas() {
    try {
      return new ResultadoDonaciones(pedirEntregadas(null, null), false);
    } catch (BackendNoDisponibleException e) {
      return new ResultadoDonaciones(DatosDeEjemplo.entregadas(), true);
    }
  }

  private List<DonacionDestacadaDto> pedirEntregadas(Integer anio, Integer mes) {
    PaginaDeDonaciones pagina;

    try {
      pagina = this.restClient.get()
          .uri(builder -> {
            var uri = builder.path(RUTA_SEGMENTADAS)
                .queryParam("estado", ESTADO_ENTREGADA)
                .queryParam("page", PRIMERA_PAGINA)
                .queryParam("size", TOPE_POR_PAGINA);
            if (anio != null) {
              uri.queryParam("anio", anio);
            }
            if (mes != null) {
              uri.queryParam("mes", mes);
            }
            return uri.build();
          })
          .retrieve()
          .body(PaginaDeDonaciones.class);
    } catch (RestClientException e) {
      throw new BackendNoDisponibleException("No se pudo consultar servicio-donaciones");
    }

    if (pagina == null) {
      throw new BackendNoDisponibleException("servicio-donaciones devolvio una respuesta vacia");
    }

    return pagina.content().stream().map(this::aDestacada).toList();
  }

  private DonacionDestacadaDto aDestacada(DonacionSegmentadaDto donacion) {
    EntidadBeneficiariaDto entidad = donacion.entidadBeneficiaria();
    UbicacionDto ubicacion = entidad == null ? null : entidad.ubicacion();
    boolean ubicada = estaUbicada(ubicacion);

    return new DonacionDestacadaDto(
        queSeDono(donacion),
        entidad == null ? "Entidad sin identificar" : entidad.razonSocial(),
        primeraFoto(donacion),
        fechaDeEntrega(donacion),
        ubicada ? ubicacion.latitud() : null,
        ubicada ? ubicacion.longitud() : null);
  }

  private boolean estaUbicada(UbicacionDto ubicacion) {
    return ubicacion != null && (ubicacion.latitud() != 0 || ubicacion.longitud() != 0);
  }

  private String queSeDono(DonacionSegmentadaDto donacion) {
    String bienes = donacion.bienes().stream()
        .map(BienDto::descripcion)
        .filter(this::tieneContenido)
        .collect(Collectors.joining(", "));

    return tieneContenido(bienes) ? bienes : donacion.descripcion();
  }

  private String primeraFoto(DonacionSegmentadaDto donacion) {
    return donacion.fotos().stream()
        .filter(this::tieneContenido)
        .findFirst()
        .orElseGet(() -> donacion.bienes().stream()
            .map(BienDto::foto)
            .filter(this::tieneContenido)
            .findFirst()
            .orElse(null));
  }

  private boolean tieneContenido(String texto) {
    return texto != null && !texto.isBlank();
  }

  private LocalDate fechaDeEntrega(DonacionSegmentadaDto donacion) {
    return donacion.historialEstados().stream()
        .filter(registro -> ESTADO_ENTREGADA.equals(registro.nombre()))
        .map(RegistroEstadoDto::fecha)
        .filter(Objects::nonNull)
        .max(Comparator.naturalOrder())
        .map(LocalDateTime::toLocalDate)
        .orElse(null);
  }

  private List<DonacionDestacadaDto> fotos(List<DonacionDestacadaDto> destacadas) {
    return destacadas.stream()
        .filter(DonacionDestacadaDto::tieneFoto)
        .limit(FOTOS_EN_LA_GRILLA)
        .toList();
  }

  private List<DonacionDestacadaDto> destacar(List<DonacionDestacadaDto> entregadas) {
    return entregadas.stream()
        .filter(donacion -> donacion.fechaEntrega() != null)
        .sorted(Comparator.comparing(DonacionDestacadaDto::fechaEntrega).reversed())
        .limit(MAX_DESTACADAS)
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
              .sorted(Comparator.comparing(DonacionDestacadaDto::fechaEntrega,
                  Comparator.nullsLast(Comparator.reverseOrder())))
              .toList();

          return new MarcadorDto(
              entrada.getKey(),
              donaciones.get(0).latitud(),
              donaciones.get(0).longitud(),
              donaciones);
        })
        .toList();
  }

  private void completarPerfil(DonantePostDto donante, SesionUsuario sesion) {
    try {
      this.restClient.put()
          .uri(RUTA_DONANTES + "/me")
          .header(HttpHeaders.AUTHORIZATION, autorizacion(sesion))
          .contentType(MediaType.APPLICATION_JSON)
          .body(donante)
          .retrieve()
          .toBodilessEntity();
    } catch (HttpClientErrorException.Unauthorized e) {
      throw new PerfilNoCompletadoException(SESION_RECHAZADA);
    } catch (HttpClientErrorException.BadRequest | HttpClientErrorException.NotFound e) {
      throw new PerfilNoCompletadoException(PERFIL_TODAVIA_NO_EXISTE);
    } catch (RestClientException e) {
      throw new PerfilNoCompletadoException(NO_SE_PUDO_COMPLETAR);
    }
  }

  private String autorizacion(SesionUsuario sesion) {
    return "Bearer " + sesion.token();
  }

  private UbicacionDto ubicacionDe(UbicacionForm form) {
    return new UbicacionDto(form.getLatitud(), form.getLongitud(), form.getBarrio());
  }
}

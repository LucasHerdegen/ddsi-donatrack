package com.donatrack.serviciologistica.services.implem;

import com.donatrack.serviciologistica.batch.AsignacionRutasJob;
import com.donatrack.serviciologistica.batch.BatchJobResult;
import com.donatrack.serviciologistica.batch.logging.BatchJobLogger;
import com.donatrack.serviciologistica.config.Deposito;
import com.donatrack.serviciologistica.domain.entregas.Bien;
import com.donatrack.serviciologistica.domain.entregas.Entrega;
import com.donatrack.serviciologistica.domain.entregas.EntregaDiaria;
import com.donatrack.serviciologistica.domain.entregas.Parada;
import com.donatrack.serviciologistica.domain.entregas.estados.TipoEstado;
import com.donatrack.serviciologistica.dtos.donaciones.DonacionAsignadaRequest;
import com.donatrack.serviciologistica.dtos.entregas.EntregaConfirmadaDto;
import com.donatrack.serviciologistica.dtos.entregas.EntregaDto;
import com.donatrack.serviciologistica.dtos.entregas.FotoEntregaDto;
import com.donatrack.serviciologistica.dtos.rutas.ParadaChoferDto;
import com.donatrack.serviciologistica.dtos.rutas.ParadaRutaDto;
import com.donatrack.serviciologistica.dtos.rutas.PuntoDto;
import com.donatrack.serviciologistica.dtos.rutas.RutaChoferDto;
import com.donatrack.serviciologistica.dtos.rutas.RutaDiariaDto;
import com.donatrack.serviciologistica.events.EntregaConfirmadaEvent;
import com.donatrack.serviciologistica.events.EntregaFallidaEvent;
import com.donatrack.serviciologistica.events.EntregaIniciadaEvent;
import com.donatrack.serviciologistica.exceptions.AccesoDenegadoException;
import com.donatrack.serviciologistica.exceptions.EntregaNullException;
import com.donatrack.serviciologistica.exceptions.InvalidTransitionException;
import com.donatrack.serviciologistica.mappers.EntregasMapper;
import com.donatrack.serviciologistica.repositories.EntregasRepository;
import com.donatrack.serviciologistica.security.UsuarioAutenticadoJwt;
import com.donatrack.serviciologistica.services.EntregasService;
import com.donatrack.serviciologistica.services.ObjectStorageService;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.net.URI;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.IntStream;
import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class EntregasServiceImplem implements EntregasService {
  private static final int MAX_FOTOS_POR_ENTREGA = 10;
  private static final int MAX_FOTO_BYTES = 5 * 1024 * 1024;
  private static final Set<String> MIMES_CARGA_PERMITIDOS =
      Set.of("image/png", "image/jpeg", "image/jpg", "image/webp");

  private final EntregasRepository entregasRepository;
  private final EntregasMapper entregasMapper;
  private final ApplicationEventPublisher eventPublisher;
  private final PublicadorService publicadorService;
  private final AsignacionRutasJob asignacionJob;
  private final BatchJobLogger batchJobLogger;
  private final ObjectStorageService objectStorageService;

  @SuppressFBWarnings("EI_EXPOSE_REP2")
  public EntregasServiceImplem(
      EntregasRepository entregasRepository,
      EntregasMapper entregasMapper,
      ApplicationEventPublisher eventPublisher,
      PublicadorService publicadorService,
      AsignacionRutasJob asignacionJob,
      BatchJobLogger batchJobLogger) {
    this(
        entregasRepository,
        entregasMapper,
        eventPublisher,
        publicadorService,
        asignacionJob,
        batchJobLogger,
        null);
  }

  @Autowired
  @SuppressFBWarnings("EI_EXPOSE_REP2")
  public EntregasServiceImplem(
      EntregasRepository entregasRepository,
      EntregasMapper entregasMapper,
      ApplicationEventPublisher eventPublisher,
      PublicadorService publicadorService,
      AsignacionRutasJob asignacionJob,
      BatchJobLogger batchJobLogger,
      ObjectStorageService objectStorageService) {
    this.entregasRepository = entregasRepository;
    this.entregasMapper = entregasMapper;
    this.eventPublisher = eventPublisher;
    this.publicadorService = publicadorService;
    this.asignacionJob = asignacionJob;
    this.batchJobLogger = batchJobLogger;
    this.objectStorageService = objectStorageService;
  }

  @Override
  public void crearEntregaConDonacion(DonacionAsignadaRequest donacion) {
    if (donacion == null || donacion.donacionId() == null) {
      return;
    }

    Entrega existente = this.entregasRepository.getEntrega(donacion.donacionId());
    if (existente != null
        && existente.getTipoEstado() != TipoEstado.DEVUELTA_DEPOSITO
        && existente.getTipoEstado() != TipoEstado.NO_RECIBIDA) {
      return;
    }

    List<Bien> bienes = resolverBienes(donacion);
    String destino = resolverDestino(donacion);
    double peso = donacion.pesoKg() > 0 ? donacion.pesoKg() : 1.0;
    double volumen = donacion.volumenM3() > 0 ? donacion.volumenM3() : 0.1;
    String codigo = resolverCodigo(donacion);

    if (existente != null) {
      if (existente.getTipoEstado() == TipoEstado.NO_RECIBIDA) {
        existente.pasarSiguienteEstado(TipoEstado.DEVUELTA_DEPOSITO);
      }
      existente.pasarSiguienteEstado(TipoEstado.PENDIENTE);
      if (donacion.donanteId() != null) {
        existente.setDonanteId(donacion.donanteId());
      }
      existente.reemplazarBienes(bienes);
      existente.setDestino(destino);
      existente.setLatitud(donacion.latitud());
      existente.setLongitud(donacion.longitud());
      existente.setPesoKg(peso);
      existente.setVolumenM3(volumen);
      existente.setEntidadBeneficiariaId(donacion.entidadBeneficiariaId());
      existente.setEntidadUsuarioId(donacion.entidadUsuarioId());
      existente.setCodigo(codigo);
      existente.setMotivoFalla(null);
      existente.setFechaEntregada(null);
      marcarParadasAnterioresComoReplanificadas(existente.getId());
      this.entregasRepository.guardarEntrega(existente);
      return;
    }

    Entrega entrega = new Entrega(
        donacion.donacionId(),
        donacion.donanteId(),
        bienes,
        destino,
        donacion.latitud(),
        donacion.longitud(),
        peso,
        volumen,
        donacion.entidadBeneficiariaId());
    entrega.setEntidadUsuarioId(donacion.entidadUsuarioId());
    entrega.setCodigo(codigo);

    this.entregasRepository.guardarEntrega(entrega);
  }

  private List<Bien> resolverBienes(DonacionAsignadaRequest donacion) {
    if (donacion.bienes() != null && !donacion.bienes().isEmpty()) {
      return donacion.bienes().stream()
          .map(b -> new Bien(b.getDescripcion(), "", b.getMagnitud(), b.getCantidad()))
          .toList();
    }
    String descripcion = donacion.descripcionDonacion() != null
        && !donacion.descripcionDonacion().isBlank()
        ? donacion.descripcionDonacion()
        : "Donación #" + donacion.donacionId();
    return List.of(new Bien(descripcion, "", "unidades", 1));
  }

  private String resolverDestino(DonacionAsignadaRequest donacion) {
    if (donacion.destino() != null && !donacion.destino().isBlank()) {
      return donacion.destino();
    }
    if (donacion.entidadNombre() != null && !donacion.entidadNombre().isBlank()) {
      return donacion.entidadNombre();
    }
    return "Destino asignado";
  }

  private String resolverCodigo(DonacionAsignadaRequest donacion) {
    return donacion.codigo() != null && !donacion.codigo().isBlank()
        ? donacion.codigo()
        : ("ENT-" + String.format("%03d", donacion.donacionId()));
  }

  @Override
  public void empezarTraslado(ObjectId entregaDiariaId) {
    EntregaDiaria entregaDiaria = this.entregasRepository.getEntregaDiaria(entregaDiariaId);

    if (entregaDiaria == null) {
      throw new EntregaNullException(
          "No se encontró la ruta diaria con ID " + entregaDiariaId);
    }

    List<Parada> paradas = entregaDiaria.getParadas();
    List<Entrega> entregas = !paradas.isEmpty()
        ? paradas.stream()
            .filter(p -> p != null && !p.isReplanificada() && p.getEntrega() != null)
            .map(Parada::getEntrega)
            .toList()
        : entregaDiaria.getEntregas();
    List<Entrega> pendientes = entregas.stream()
        .filter(e -> e != null
            && (e.getTipoEstado() == null || e.getTipoEstado() == TipoEstado.PENDIENTE))
        .toList();

    if (!entregas.isEmpty() && pendientes.isEmpty()) {
      throw new InvalidTransitionException(
          "La ruta no tiene entregas pendientes para iniciar el traslado");
    }

    pendientes.forEach(e -> {
      e.pasarSiguienteEstado(TipoEstado.EN_TRASLADO);
      this.entregasRepository.guardarEntrega(e);
      this.eventPublisher.publishEvent(new EntregaIniciadaEvent(e.getId()));
      publicadorService.publicarDonacionEnTraslado(e.getId());
    });
  }

  @Override
  public EntregaDto cargarFotos(Long entregaId, EntregaConfirmadaDto entregaConfirmadaDto) {
    Entrega entrega = this.entregasRepository.getEntrega(entregaId);

    if (entrega == null) {
      throw new EntregaNullException("No se encontró la entrega con ID " + entregaId);
    }

    return procesarCargaFotos(entregaId, entrega, entregaConfirmadaDto);
  }

  @Override
  public EntregaDto cargarFotos(
      Long entregaId,
      EntregaConfirmadaDto entregaConfirmadaDto,
      UsuarioAutenticadoJwt usuario) {
    Entrega entrega = this.entregasRepository.getEntrega(entregaId);

    if (entrega == null) {
      throw new EntregaNullException("No se encontró la entrega con ID " + entregaId);
    }

    boolean autorizado = usuario != null
        && (usuario.esAdmin()
            || (usuario.esEntidad()
                && usuario.id() != null
                && Objects.equals(usuario.id(), entrega.getEntidadUsuarioIdEfectivo())));
    if (!autorizado) {
      throw new AccesoDenegadoException(
          "No tenés permisos para confirmar la recepción de esta entrega");
    }

    return procesarCargaFotos(entregaId, entrega, entregaConfirmadaDto);
  }

  private EntregaDto procesarCargaFotos(
      Long entregaId,
      Entrega entrega,
      EntregaConfirmadaDto entregaConfirmadaDto) {
    List<String> fotosEntrantes =
        entregaConfirmadaDto != null ? entregaConfirmadaDto.getFotos() : List.of();
    validarFotosEntrantes(fotosEntrantes);

    final int indiceInicial = entrega.getFotos().size();
    entrega.pasarSiguienteEstado(TipoEstado.ENTREGADA);

    String carpetaEntrega = "entregas/" + entregaId;
    List<String> fotosAlmacenadas = this.objectStorageService != null
        ? fotosEntrantes.stream()
            .map(foto -> this.objectStorageService.almacenarImagen(foto, carpetaEntrega))
            .toList()
        : fotosEntrantes;

    entrega.agregarFotos(fotosAlmacenadas);
    entrega.setFechaEntregada(LocalDate.now());

    this.entregasRepository.guardarEntrega(entrega);

    int cantidadAgregadas = fotosAlmacenadas.size();
    List<String> fotosUrls = IntStream.range(0, cantidadAgregadas)
        .mapToObj(offset -> {
          String valor = fotosAlmacenadas.get(offset);
          if (valor != null && (valor.startsWith("http://") || valor.startsWith("https://"))) {
            return valor;
          }
          return "/api/entregas/" + entregaId + "/fotos/" + (indiceInicial + offset);
        })
        .toList();

    int cantidadItems = entrega.getBienes().stream().mapToInt(Bien::getCantidad).sum();
    if (cantidadItems <= 0) {
      cantidadItems = 1;
    }

    this.publicadorService.publicarDonacionEntregada(
        entregaId,
        entrega.getDonanteId(),
        entrega.getEntidadBeneficiariaId(),
        cantidadItems,
        entrega.getFechaEntregada(),
        fotosUrls);
    this.eventPublisher.publishEvent(new EntregaConfirmadaEvent(entregaId));

    return this.entregasMapper.entregaToEntregaDto(entrega);
  }

  private void validarFotosEntrantes(List<String> fotos) {
    if (fotos == null || fotos.isEmpty()) {
      throw new IllegalArgumentException(
          "Se requiere al menos una foto para confirmar la recepción de la entrega");
    }
    if (fotos.size() > MAX_FOTOS_POR_ENTREGA) {
      throw new IllegalArgumentException(
          "Se permiten como máximo " + MAX_FOTOS_POR_ENTREGA + " fotos por confirmación");
    }
    for (String foto : fotos) {
      validarFotoIndividual(foto);
    }
  }

  private void validarFotoIndividual(String raw) {
    if (raw == null || raw.isBlank()) {
      throw new IllegalArgumentException("Cada foto debe contener datos válidos");
    }
    String trimmed = raw.trim();
    String base64Payload = trimmed;
    if (trimmed.startsWith("data:")) {
      int comaIdx = trimmed.indexOf(',');
      if (comaIdx <= 5) {
        throw new IllegalArgumentException(
            "Formato de imagen inválido: solo se permiten fotos PNG, JPG, JPEG o WebP.");
      }
      String header = trimmed.substring(5, comaIdx).toLowerCase(Locale.ROOT);
      int semiIdx = header.indexOf(';');
      String mime = (semiIdx >= 0 ? header.substring(0, semiIdx) : header).trim();
      if (!MIMES_CARGA_PERMITIDOS.contains(mime) || !header.contains(";base64")) {
        throw new IllegalArgumentException(
            "Formato de imagen no soportado: solo se permiten fotos PNG, JPG, JPEG o WebP.");
      }
      base64Payload = trimmed.substring(comaIdx + 1).trim();
    }

    byte[] bytes;
    try {
      bytes = Base64.getDecoder().decode(base64Payload);
    } catch (IllegalArgumentException ex) {
      throw new IllegalArgumentException(
          "Contenido de foto inválido: solo se permiten imágenes PNG, JPG, JPEG o WebP.", ex);
    }
    if (bytes.length == 0 || bytes.length > MAX_FOTO_BYTES) {
      throw new IllegalArgumentException(
          "Cada imagen debe contener datos y pesar como máximo 5 MB.");
    }
    if (!esPng(bytes) && !esJpeg(bytes) && !esWebp(bytes)) {
      throw new IllegalArgumentException(
          "El archivo no corresponde a una imagen válida en formato PNG, JPG, JPEG o WebP.");
    }
  }

  @Override
  public FotoEntregaDto obtenerFoto(Long entregaId, int index) {
    Entrega entrega = this.entregasRepository.getEntrega(entregaId);
    if (entrega == null) {
      throw new EntregaNullException("No se encontró la entrega con ID " + entregaId);
    }
    List<String> fotos = entrega.getFotos();
    if (index < 0 || index >= fotos.size()) {
      throw new EntregaNullException(
          "Foto no encontrada para entrega " + entregaId + " en índice " + index);
    }
    return decodificarFoto(entregaId, fotos.get(index));
  }

  private FotoEntregaDto decodificarFoto(Long entregaId, String raw) {
    if (raw == null || raw.isBlank()) {
      throw new EntregaNullException("Contenido de foto inválido para entrega " + entregaId);
    }
    String trimmed = raw.trim();
    if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
      try {
        URI uri = URI.create(trimmed);
        if (uri.getHost() == null || uri.getHost().isBlank()) {
          throw new EntregaNullException("URL de foto inválida para entrega " + entregaId);
        }
        return FotoEntregaDto.redireccion(uri.toString());
      } catch (IllegalArgumentException ex) {
        throw new EntregaNullException("URL de foto inválida para entrega " + entregaId);
      }
    }
    String base64Payload = trimmed;
    String contentType = null;

    if (trimmed.startsWith("data:")) {
      int comaIdx = trimmed.indexOf(',');
      if (comaIdx < 0) {
        throw new EntregaNullException("Contenido de foto inválido para entrega " + entregaId);
      }
      String header = trimmed.substring(5, comaIdx);
      int semiIdx = header.indexOf(';');
      String mime = (semiIdx >= 0 ? header.substring(0, semiIdx) : header)
          .trim()
          .toLowerCase(Locale.ROOT);
      if (mime.startsWith("image/")) {
        contentType = mime;
      }
      base64Payload = trimmed.substring(comaIdx + 1).trim();
    }

    byte[] bytes;
    try {
      bytes = Base64.getDecoder().decode(base64Payload);
    } catch (IllegalArgumentException ex) {
      throw new EntregaNullException("Contenido de foto inválido para entrega " + entregaId);
    }
    if (bytes.length == 0) {
      throw new EntregaNullException("Contenido de foto inválido para entrega " + entregaId);
    }
    if (contentType == null) {
      contentType = detectarContentType(bytes);
    }
    return new FotoEntregaDto(bytes, contentType);
  }

  private String detectarContentType(byte[] bytes) {
    if (esPng(bytes)) {
      return "image/png";
    }
    if (esJpeg(bytes)) {
      return "image/jpeg";
    }
    if (bytes.length >= 4
        && bytes[0] == 'G'
        && bytes[1] == 'I'
        && bytes[2] == 'F'
        && bytes[3] == '8') {
      return "image/gif";
    }
    if (esWebp(bytes)) {
      return "image/webp";
    }
    return "image/jpeg";
  }

  private boolean esPng(byte[] bytes) {
    return bytes.length >= 4
        && (bytes[0] & 0xFF) == 0x89
        && bytes[1] == 0x50
        && bytes[2] == 0x4E
        && bytes[3] == 0x47;
  }

  private boolean esJpeg(byte[] bytes) {
    return bytes.length >= 3
        && (bytes[0] & 0xFF) == 0xFF
        && (bytes[1] & 0xFF) == 0xD8
        && (bytes[2] & 0xFF) == 0xFF;
  }

  private boolean esWebp(byte[] bytes) {
    return bytes.length >= 12
        && bytes[0] == 'R'
        && bytes[1] == 'I'
        && bytes[2] == 'F'
        && bytes[3] == 'F'
        && bytes[8] == 'W'
        && bytes[9] == 'E'
        && bytes[10] == 'B'
        && bytes[11] == 'P';
  }

  @Override
  public List<EntregaDto> obtenerEntregasPorEstado(TipoEstado tipoEstado) {
    return this.entregasRepository.getEntregas(e -> e.getTipoEstado() == tipoEstado)
        .stream()
        .map(this.entregasMapper::entregaToEntregaDto)
        .toList();
  }

  @Override
  public List<RutaDiariaDto> obtenerRutasDiarias(LocalDate fecha) {
    PuntoDto deposito = new PuntoDto(Deposito.LATITUD, Deposito.LONGITUD);
    List<EntregaDiaria> entregasDiarias = this.entregasRepository.getEntregasDiarias(fecha);
    if (entregasDiarias == null || entregasDiarias.isEmpty()) {
      entregasDiarias = resolverRutasDiariasFallback();
    }
    if (entregasDiarias == null || entregasDiarias.isEmpty()) {
      return List.of();
    }

    Map<String, List<EntregaDiaria>> rutasPorCamion = new LinkedHashMap<>();
    for (EntregaDiaria ed : entregasDiarias) {
      if (ed == null || ed.getCamion() == null || ed.getCamion().getId() == null) {
        continue;
      }
      String camionId = ed.getCamion().getId().toHexString();
      rutasPorCamion.computeIfAbsent(camionId, ignored -> new ArrayList<>()).add(ed);
    }

    List<RutaDiariaDto> resultado = new ArrayList<>(rutasPorCamion.size());
    for (List<EntregaDiaria> rutasCamion : rutasPorCamion.values()) {
      resultado.add(consolidarRutasDeCamion(rutasCamion, deposito));
    }
    return List.copyOf(resultado);
  }

  private RutaDiariaDto consolidarRutasDeCamion(
      List<EntregaDiaria> rutasCamion,
      PuntoDto deposito) {
    if (rutasCamion.size() == 1) {
      return toRutaDiariaDto(rutasCamion.get(0), deposito);
    }

    List<EntregaDiaria> ordenadas = rutasCamion.stream()
        .sorted(Comparator
            .comparing(EntregaDiaria::getFechaEntrega,
                Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(EntregaDiaria::getTiempoInicio,
                Comparator.nullsLast(Comparator.naturalOrder())))
        .toList();

    EntregaDiaria referencia = ordenadas.get(0);
    String camionId = referencia.getCamion().getId().toHexString();
    String patente = referencia.getCamion().getPatente();

    List<ParadaRutaDto> paradasConsolidadas = new ArrayList<>();
    Set<Long> entregasIncluidas = new HashSet<>();
    int numeroParada = 1;

    for (EntregaDiaria diaria : ordenadas) {
      List<Parada> paradasOrdenadas = diaria.getParadas().stream()
          .filter(p -> p != null && p.getEntrega() != null)
          .sorted(Comparator.comparingInt(Parada::getNumero))
          .toList();

      for (Parada parada : paradasOrdenadas) {
        Entrega entrega = parada.getEntrega();
        Long entregaId = entrega.getId();
        if (entregaId != null && !entregasIncluidas.add(entregaId)) {
          continue;
        }
        paradasConsolidadas.add(new ParadaRutaDto(
            numeroParada++,
            entrega.getDestino(),
            entrega.getLatitud(),
            entrega.getLongitud()
        ));
      }
    }

    log.warn(
        "Se consolidaron {} rutas diarias para el camion {} ({}) en una unica ruta con {} paradas",
        ordenadas.size(), patente, camionId, paradasConsolidadas.size());

    return new RutaDiariaDto(camionId, patente, deposito, paradasConsolidadas);
  }

  private List<EntregaDiaria> resolverRutasDiariasFallback() {
    List<EntregaDiaria> todas = this.entregasRepository.getEntregasDiarias();
    if (todas == null || todas.isEmpty()) {
      return List.of();
    }

    List<EntregaDiaria> activas = todas.stream()
        .filter(this::tieneEntregasActivas)
        .toList();
    if (!activas.isEmpty()) {
      return activas;
    }

    LocalDate fechaMasReciente = todas.stream()
        .map(EntregaDiaria::getFechaEntrega)
        .filter(Objects::nonNull)
        .max(LocalDate::compareTo)
        .orElse(null);

    if (fechaMasReciente == null) {
      return todas;
    }
    return todas.stream()
        .filter(ed -> fechaMasReciente.equals(ed.getFechaEntrega()))
        .toList();
  }

  private void marcarParadasAnterioresComoReplanificadas(Long entregaId) {
    if (entregaId == null) {
      return;
    }
    List<EntregaDiaria> diarias = this.entregasRepository.getEntregasDiarias();
    if (diarias == null || diarias.isEmpty()) {
      return;
    }
    for (EntregaDiaria diaria : diarias) {
      if (diaria == null) {
        continue;
      }
      boolean modificada = false;
      for (Parada parada : diaria.getParadas()) {
        if (parada != null
            && !parada.isReplanificada()
            && parada.getEntrega() != null
            && Objects.equals(entregaId, parada.getEntrega().getId())) {
          parada.setReplanificada(true);
          modificada = true;
        }
      }
      if (modificada) {
        this.entregasRepository.guardarEntregaDiaria(diaria);
      }
    }
  }

  private boolean tieneEntregasActivas(EntregaDiaria ed) {
    return ed != null && ed.tieneEntregasActivas();
  }

  @Override
  public List<RutaChoferDto> obtenerRutasChofer() {
    List<EntregaDiaria> rutas = this.entregasRepository.getEntregasDiarias(LocalDate.now());
    if (rutas == null || rutas.isEmpty()) {
      rutas = this.entregasRepository.getEntregasDiarias();
    }
    if (rutas == null) {
      return List.of();
    }

    return rutas.stream()
        .filter(ed -> ed != null && ed.getCamion() != null && ed.getCamion().getId() != null)
        .sorted(Comparator.comparing(
            EntregaDiaria::getFechaEntrega,
            Comparator.nullsLast(Comparator.reverseOrder())))
        .map(this::toRutaChoferDto)
        .toList();
  }

  private RutaDiariaDto toRutaDiariaDto(EntregaDiaria entregaDiaria, PuntoDto deposito) {
    List<ParadaRutaDto> paradas = entregaDiaria.getParadas().stream()
        .filter(p -> p != null && !p.isReplanificada() && p.getEntrega() != null)
        .sorted(Comparator.comparingInt(Parada::getNumero))
        .map(p -> new ParadaRutaDto(
            p.getNumero(),
            p.getEntrega().getDestino(),
            p.getEntrega().getLatitud(),
            p.getEntrega().getLongitud()
        ))
        .toList();

    return new RutaDiariaDto(
        entregaDiaria.getCamion().getId().toHexString(),
        entregaDiaria.getCamion().getPatente(),
        deposito,
        paradas
    );
  }

  private RutaChoferDto toRutaChoferDto(EntregaDiaria entregaDiaria) {
    List<ParadaChoferDto> paradas = entregaDiaria.getParadas().stream()
        .filter(p -> p != null && p.getEntrega() != null)
        .sorted(Comparator.comparingInt(Parada::getNumero))
        .map(this::toParadaChoferDto)
        .toList();

    boolean tienePendientes = paradas.stream()
        .anyMatch(p -> TipoEstado.PENDIENTE.name().equals(p.estado()));

    String entregaDiariaId = entregaDiaria.getId() != null
        ? entregaDiaria.getId().toHexString()
        : "";

    return new RutaChoferDto(
        entregaDiariaId,
        entregaDiaria.getCamion().getId().toHexString(),
        entregaDiaria.getCamion().getPatente(),
        entregaDiaria.getFechaEntrega(),
        entregaDiaria.getDuracion(),
        (int) Math.round(entregaDiaria.getDistancia()),
        tienePendientes,
        paradas
    );
  }

  private ParadaChoferDto toParadaChoferDto(Parada parada) {
    Entrega entrega = parada.getEntrega();
    String estado;
    if (parada.isReplanificada()) {
      estado = TipoEstado.DEVUELTA_DEPOSITO.name();
    } else {
      estado = entrega.getTipoEstado() != null
          ? entrega.getTipoEstado().name()
          : TipoEstado.PENDIENTE.name();
    }
    List<String> bienes = entrega.getBienes().stream()
        .map(this::formatearBien)
        .toList();

    return new ParadaChoferDto(
        parada.getNumero(),
        entrega.getId(),
        entrega.getCodigo(),
        entrega.getDestino(),
        entrega.getLatitud(),
        entrega.getLongitud(),
        estado,
        entrega.getMotivoFalla(),
        bienes
    );
  }

  private String formatearBien(Bien bien) {
    String magnitud = bien.getMagnitud() != null && !bien.getMagnitud().isBlank()
        ? " " + bien.getMagnitud()
        : "";
    String descripcion = bien.getDescripcion() != null ? bien.getDescripcion() : "";
    return bien.getCantidad() + magnitud + " - " + descripcion;
  }

  @Override
  public EntregaDto registrarFalla(Long entregaId, String motivo) {
    if (motivo == null || motivo.isBlank()) {
      throw new IllegalArgumentException("El motivo de la entrega fallida es obligatorio");
    }

    Entrega entrega = this.entregasRepository.getEntrega(entregaId);

    if (entrega == null) {
      throw new EntregaNullException("No se encontró la entrega con ID " + entregaId);
    }

    return procesarFalla(entregaId, entrega, motivo.trim());
  }

  @Override
  public EntregaDto registrarFalla(Long entregaId, String motivo, UsuarioAutenticadoJwt usuario) {
    if (motivo == null || motivo.isBlank()) {
      throw new IllegalArgumentException("El motivo de la entrega fallida es obligatorio");
    }

    Entrega entrega = this.entregasRepository.getEntrega(entregaId);

    if (entrega == null) {
      throw new EntregaNullException("No se encontró la entrega con ID " + entregaId);
    }

    boolean autorizado = usuario != null
        && (usuario.esAdmin()
            || usuario.esChofer()
            || (usuario.esEntidad()
                && usuario.id() != null
                && Objects.equals(usuario.id(), entrega.getEntidadUsuarioIdEfectivo())));
    if (!autorizado) {
      throw new AccesoDenegadoException(
          "No tenés permisos para reportar una falla sobre esta entrega");
    }

    return procesarFalla(entregaId, entrega, motivo.trim());
  }

  private EntregaDto procesarFalla(Long entregaId, Entrega entrega, String motivoLimpio) {
    entrega.pasarSiguienteEstado(TipoEstado.NO_RECIBIDA);
    entrega.setMotivoFalla(motivoLimpio);

    this.entregasRepository.guardarEntrega(entrega);

    this.eventPublisher.publishEvent(new EntregaFallidaEvent(entregaId, motivoLimpio));
    this.publicadorService.publicarDonacionFallida(entregaId, motivoLimpio);

    return this.entregasMapper.entregaToEntregaDto(entrega);
  }

  @Override
  public EntregaDto regresarDeposito(Long entregaId) {
    Entrega entrega = this.entregasRepository.getEntrega(entregaId);

    if (entrega == null) {
      throw new EntregaNullException("No se encontró la entrega con ID " + entregaId);
    }

    entrega.pasarSiguienteEstado(TipoEstado.DEVUELTA_DEPOSITO);
    entrega.setMotivoFalla(null);

    this.entregasRepository.guardarEntrega(entrega);

    this.publicadorService.publicarDonacionEnDeposito(entregaId);

    return this.entregasMapper.entregaToEntregaDto(entrega);
  }

  @Override
  public void planificarRutasAsync() {
    CompletableFuture.runAsync(() -> {
      try {
        BatchJobResult resultado = this.asignacionJob.ejecutar();
        if (resultado != null) {
          this.batchJobLogger.finJob(resultado);
        }
      } catch (Exception e) {
        this.batchJobLogger.errorJob(this.asignacionJob.getNombre(), e);
      }
    });
  }
}

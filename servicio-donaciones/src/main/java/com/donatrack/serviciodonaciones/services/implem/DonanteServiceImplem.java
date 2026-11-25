package com.donatrack.serviciodonaciones.services.implem;

import com.donatrack.serviciodonaciones.domain.donantes.Donante;
import com.donatrack.serviciodonaciones.domain.donantes.DonantePendiente;
import com.donatrack.serviciodonaciones.domain.donantes.TipoDonante;
import com.donatrack.serviciodonaciones.domain.importadorcsv.DonanteInput;
import com.donatrack.serviciodonaciones.domain.importadorcsv.FactoryDonante;
import com.donatrack.serviciodonaciones.domain.importadorcsv.ImportadorCsv;
import com.donatrack.serviciodonaciones.dtos.donantes.DonanteDto;
import com.donatrack.serviciodonaciones.dtos.donantes.DonantePostDto;
import com.donatrack.serviciodonaciones.dtos.donantes.DonanteQuery;
import com.donatrack.serviciodonaciones.events.CrearUsuarioEvent;
import com.donatrack.serviciodonaciones.events.DonanteActualizadoEvent;
import com.donatrack.serviciodonaciones.events.DonanteContactoActualizadoEvent;
import com.donatrack.serviciodonaciones.events.NotificacionBienvenidaEvent;
import com.donatrack.serviciodonaciones.events.UsuarioRegistradoEvent;
import com.donatrack.serviciodonaciones.exceptions.DonanteNullException;
import com.donatrack.serviciodonaciones.mappers.DonanteMapper;
import com.donatrack.serviciodonaciones.repositories.DonantePendienteRepository;
import com.donatrack.serviciodonaciones.repositories.DonanteRepository;
import com.donatrack.serviciodonaciones.services.DonanteService;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

@Slf4j
@Service
public class DonanteServiceImplem implements DonanteService {

  private static final int TAMANO_LOTE_CSV = 500;
  private static final int TAMANO_SUBLOTE_INSERT = 250;
  private static final int UMBRAL_IMPORTACION_MASIVA = 100;

  private final DonanteRepository donanteRepository;
  private final DonanteMapper donanteMapper;
  private final DonantePendienteRepository donantePendienteRepository;
  private final ApplicationEventPublisher applicationEventPublisher;
  private final TransactionTemplate transactionTemplate;
  private final JdbcTemplate jdbcTemplate;

  @Autowired
  public DonanteServiceImplem(
      DonanteRepository donanteRepository,
      DonanteMapper donanteMapper,
      DonantePendienteRepository donantePendienteRepository,
      ApplicationEventPublisher applicationEventPublisher,
      PlatformTransactionManager transactionManager,
      JdbcTemplate jdbcTemplate) {
    this.donanteRepository = donanteRepository;
    this.donanteMapper = donanteMapper;
    this.donantePendienteRepository = donantePendienteRepository;
    this.applicationEventPublisher = applicationEventPublisher;
    this.transactionTemplate = new TransactionTemplate(transactionManager);
    this.jdbcTemplate = jdbcTemplate;
  }

  @Override
  public List<DonanteDto> getDonantes() {
    return this.donanteRepository.findAll().stream()
        .map(this.donanteMapper::donanteToDonanteDto)
        .collect(Collectors.toList());
  }

  @Override
  public Page<DonanteDto> getDonantes(DonanteQuery query) {
    DonanteQuery queryEfectiva = query != null ? query : new DonanteQuery();

    int pageNumber = queryEfectiva.getPage() != null && queryEfectiva.getPage() > 0
        ? queryEfectiva.getPage() - 1
        : 0;
    int pageSize = queryEfectiva.getSize() != null && queryEfectiva.getSize() > 0
        ? queryEfectiva.getSize()
        : 10;
    Pageable pageable = PageRequest.of(pageNumber, pageSize);

    return this.donanteRepository.findConFiltros(queryEfectiva, pageable)
        .map(this.donanteMapper::donanteToDonanteDto);
  }

  @Override
  public DonanteDto getDonante(Long id) {
    var donante = this.donanteRepository.findById(id)
        .orElseThrow(() -> new DonanteNullException("El donante no fue encontrado"));

    return this.donanteMapper.donanteToDonanteDto(donante);
  }

  @Override
  public DonanteDto createDonante(Long id, DonantePostDto donantePostDto) {
    var donante = this.donanteMapper.donantePostDtoToDonante(id, donantePostDto);
    var savedDonante = this.donanteRepository.save(donante);

    return this.donanteMapper.donanteToDonanteDto(savedDonante);
  }

  @Override
  @Transactional
  public DonanteDto updateDonante(Long id, DonantePostDto donantePostDto) {
    var donante = this.donanteRepository.findById(id)
        .orElseThrow(() -> new DonanteNullException("El donante no fue encontrado"));

    this.donanteMapper.updateDonanteFromDto(donantePostDto, donante);
    this.donanteRepository.save(donante);
    publicarNombreActualizado(donante);

    return this.donanteMapper.donanteToDonanteDto(donante);
  }

  @Override
  public void deleteDonante(Long id) {
    this.donanteRepository.deleteById(id);
  }

  @Override
  public void validarCsv(byte[] contenidoCsv) {
    ImportadorCsv.validarYParsear(contenidoCsv);
  }

  @Override
  @Async
  public void importarDonantesCsv(byte[] contenidoCsv) {
    List<DonanteInput> donantesInput = ImportadorCsv.validarYParsear(contenidoCsv);
    List<FilaImportada> filasUnicas = prepararYDeduplicar(donantesInput);
    boolean esLoteMasivo = filasUnicas.size() > UMBRAL_IMPORTACION_MASIVA;

    int totalActualizados = 0;
    int totalEncolados = 0;

    for (int inicio = 0; inicio < filasUnicas.size(); inicio += TAMANO_LOTE_CSV) {
      int fin = Math.min(inicio + TAMANO_LOTE_CSV, filasUnicas.size());
      List<FilaImportada> lote = filasUnicas.subList(inicio, fin);
      ResultadoLote resultado = procesarLoteCsv(lote, esLoteMasivo);
      totalActualizados += resultado.actualizados();
      totalEncolados += resultado.encolados();
    }

    log.info(
        "Importación CSV finalizada: filas={}, únicas={}, actualizadas={}, nuevasEncoladas={}, "
            + "masivo={}",
        donantesInput.size(),
        filasUnicas.size(),
        totalActualizados,
        totalEncolados,
        esLoteMasivo);
  }

  private List<FilaImportada> prepararYDeduplicar(List<DonanteInput> donantesInput) {
    Map<String, FilaImportada> porEmail = new LinkedHashMap<>();
    Map<Long, String> emailPorDocumento = new HashMap<>();

    for (DonanteInput input : donantesInput) {
      Donante donanteDomain = FactoryDonante.crearDonante(input);
      String emailNormalizado = normalizarEmail(input.getEmail());
      Long documento = donanteDomain.getDocumento();

      if (documento != null) {
        String emailPrevio = emailPorDocumento.put(documento, emailNormalizado);
        if (emailPrevio != null && !emailPrevio.equals(emailNormalizado)) {
          porEmail.remove(emailPrevio);
        }
      }

      porEmail.put(
          emailNormalizado,
          new FilaImportada(donanteDomain, emailNormalizado, input.getTelefono()));
    }

    return new ArrayList<>(porEmail.values());
  }

  private ResultadoLote procesarLoteCsv(List<FilaImportada> lote, boolean esLoteMasivo) {
    ResultadoLote resultado = this.transactionTemplate.execute(status -> {
      List<Long> documentos = lote.stream()
          .map(f -> f.donante().getDocumento())
          .filter(doc -> doc != null)
          .toList();

      Map<Long, Donante> existentesPorDocumento = new HashMap<>();
      if (!documentos.isEmpty()) {
        for (Donante existente : this.donanteRepository.findAllByDocumentoIn(documentos)) {
          if (existente.getDocumento() != null) {
            existentesPorDocumento.put(existente.getDocumento(), existente);
          }
        }
      }

      List<Donante> paraActualizar = new ArrayList<>();
      List<ActualizacionDonante> actualizaciones = new ArrayList<>();
      List<FilaImportada> nuevos = new ArrayList<>();

      for (FilaImportada fila : lote) {
        Long doc = fila.donante().getDocumento();
        Donante existente = doc != null ? existentesPorDocumento.get(doc) : null;
        if (existente != null) {
          aplicarDatosCsv(existente, fila.donante());
          paraActualizar.add(existente);
          actualizaciones.add(new ActualizacionDonante(existente, fila.email(), fila.telefono()));
        } else {
          nuevos.add(fila);
        }
      }

      if (!paraActualizar.isEmpty()) {
        this.donanteRepository.saveAll(paraActualizar);
        for (ActualizacionDonante act : actualizaciones) {
          publicarNombreActualizado(act.donante());
          this.applicationEventPublisher.publishEvent(
              new DonanteContactoActualizadoEvent(
                  act.donante().getId(), act.email(), act.telefono()));
        }
      }

      if (!nuevos.isEmpty()) {
        List<String> emailsNuevos = nuevos.stream()
            .map(FilaImportada::email)
            .toList();
        Map<String, DonantePendiente> pendientesExistentes = new HashMap<>();
        for (DonantePendiente p : this.donantePendienteRepository.findAllByEmailIn(emailsNuevos)) {
          pendientesExistentes.put(normalizarEmail(p.getEmail()), p);
        }

        List<DonantePendiente> pendientesAActualizar = new ArrayList<>();
        List<DonantePendiente> pendientesNuevos = new ArrayList<>(nuevos.size());
        List<CrearUsuarioEvent> eventos = new ArrayList<>(nuevos.size());

        for (FilaImportada fila : nuevos) {
          String generatedPassword = UUID.randomUUID().toString().substring(0, 8);
          Donante domain = fila.donante();
          DonantePendiente pendiente = pendientesExistentes.getOrDefault(
              fila.email(),
              new DonantePendiente());

          pendiente.setNombre(domain.getNombre());
          pendiente.setApellido(domain.getApellido());
          pendiente.setDocumento(domain.getDocumento());
          pendiente.setTipoDonante(domain.getTipoDonante());
          pendiente.setRazonSocial(domain.getRazonSocial());
          pendiente.setEmail(fila.email());
          pendiente.setTelefono(fila.telefono());
          pendiente.setPasswordGenerada(generatedPassword);
          pendiente.setOrigenMasivo(esLoteMasivo);

          if (pendiente.getId() != null) {
            pendientesAActualizar.add(pendiente);
          } else {
            pendientesNuevos.add(pendiente);
          }
          eventos.add(new CrearUsuarioEvent(
              fila.email(),
              fila.email(),
              "DONANTE",
              generatedPassword));
        }

        if (!pendientesAActualizar.isEmpty()) {
          this.donantePendienteRepository.saveAll(pendientesAActualizar);
        }
        if (!pendientesNuevos.isEmpty()) {
          insertarPendientesEnLotes(pendientesNuevos);
        }
        for (CrearUsuarioEvent evento : eventos) {
          this.applicationEventPublisher.publishEvent(evento);
        }
      }

      return new ResultadoLote(paraActualizar.size(), nuevos.size());
    });

    return resultado != null ? resultado : new ResultadoLote(0, 0);
  }

  private void insertarPendientesEnLotes(List<DonantePendiente> pendientes) {
    if (this.jdbcTemplate == null) {
      this.donantePendienteRepository.saveAll(pendientes);
      return;
    }
    for (int inicio = 0; inicio < pendientes.size(); inicio += TAMANO_SUBLOTE_INSERT) {
      int fin = Math.min(inicio + TAMANO_SUBLOTE_INSERT, pendientes.size());
      insertarSublotePendientes(pendientes.subList(inicio, fin));
    }
  }

  private void insertarSublotePendientes(List<DonantePendiente> sublote) {
    String placeholders = String.join(
        ", ",
        Collections.nCopies(sublote.size(), "(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)"));
    String sql = "INSERT INTO donante_pendiente "
        + "(nombre, apellido, documento, genero, razon_social, rubro, "
        + "tipo_donante, email, telefono, password_generada, origen_masivo) "
        + "VALUES " + placeholders;
    Object[] params = new Object[sublote.size() * 11];
    int idx = 0;
    for (DonantePendiente p : sublote) {
      params[idx++] = p.getNombre();
      params[idx++] = p.getApellido();
      params[idx++] = p.getDocumento();
      params[idx++] = p.getGenero();
      params[idx++] = p.getRazonSocial();
      params[idx++] = p.getRubro();
      params[idx++] = p.getTipoDonante() != null ? p.getTipoDonante().name() : null;
      params[idx++] = p.getEmail();
      params[idx++] = p.getTelefono();
      params[idx++] = p.getPasswordGenerada();
      params[idx++] = Boolean.TRUE.equals(p.getOrigenMasivo());
    }
    this.jdbcTemplate.update(sql, params);
  }

  private void aplicarDatosCsv(Donante destino, Donante origen) {
    destino.setNombre(origen.getNombre());
    destino.setApellido(origen.getApellido());
    destino.setRazonSocial(origen.getRazonSocial());
    destino.setTipoDonante(origen.getTipoDonante());
    if (origen.getDocumento() != null) {
      destino.setDocumento(origen.getDocumento());
    }
  }

  private String normalizarEmail(String email) {
    return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
  }

  private void publicarNombreActualizado(Donante donante) {
    if (donante == null || donante.getId() == null) {
      return;
    }
    String nombreLegible = resolverNombreLegible(donante);
    if (nombreLegible != null) {
      this.applicationEventPublisher.publishEvent(
          new DonanteActualizadoEvent(donante.getId(), nombreLegible));
    }
  }

  private String resolverNombreLegible(Donante donante) {
    if (donante.getTipoDonante() != TipoDonante.PERSONA
        && donante.getRazonSocial() != null
        && !donante.getRazonSocial().isBlank()) {
      return donante.getRazonSocial().trim();
    }
    String nombre = donante.getNombre() != null ? donante.getNombre().trim() : "";
    String apellido = donante.getApellido() != null ? donante.getApellido().trim() : "";
    String completo = (nombre + " " + apellido).trim();
    if (!completo.isBlank()) {
      return completo;
    }
    if (donante.getRazonSocial() != null && !donante.getRazonSocial().isBlank()) {
      return donante.getRazonSocial().trim();
    }
    return null;
  }

  @Override
  @Transactional
  public void finalizarCreacionDonante(UsuarioRegistradoEvent event) {
    String emailNormalizado = normalizarEmail(event.email());
    Optional<DonantePendiente> pendienteOpt =
        this.donantePendienteRepository.findFirstByEmailOrderByIdDesc(emailNormalizado);
    if (pendienteOpt.isEmpty() && event.email() != null
        && !event.email().equals(emailNormalizado)) {
      pendienteOpt = this.donantePendienteRepository.findFirstByEmailOrderByIdDesc(event.email());
    }

    Optional<Donante> donanteExistenteOpt = this.donanteRepository.findById(event.id());

    if (pendienteOpt.isPresent()) {
      DonantePendiente pendiente = pendienteOpt.get();

      if (donanteExistenteOpt.isPresent()) {
        Donante existente = donanteExistenteOpt.get();
        existente.setNombre(pendiente.getNombre());
        existente.setApellido(pendiente.getApellido());
        existente.setRazonSocial(pendiente.getRazonSocial());
        existente.setTipoDonante(pendiente.getTipoDonante());
        if (pendiente.getDocumento() != null) {
          existente.setDocumento(pendiente.getDocumento());
        }
        this.donanteRepository.save(existente);
        publicarNombreActualizado(existente);
        this.applicationEventPublisher.publishEvent(
            new DonanteContactoActualizadoEvent(
                event.id(), pendiente.getEmail(), pendiente.getTelefono()));
      } else {
        Donante donante = Donante.builder()
            .id(event.id())
            .nombre(pendiente.getNombre())
            .apellido(pendiente.getApellido())
            .documento(pendiente.getDocumento())
            .genero(pendiente.getGenero())
            .razonSocial(pendiente.getRazonSocial())
            .rubro(pendiente.getRubro())
            .tipoDonante(pendiente.getTipoDonante())
            .build();

        this.donanteRepository.save(donante);
        publicarNombreActualizado(donante);

        this.applicationEventPublisher.publishEvent(new NotificacionBienvenidaEvent(
            event.id(),
            "¡Bienvenido a DonaTrack! Tu cuenta fue creada. Tu contraseña temporal es: "
                + pendiente.getPasswordGenerada(),
            pendiente.getEmail(),
            pendiente.getTelefono(),
            Boolean.TRUE.equals(pendiente.getOrigenMasivo())));
      }

      this.donantePendienteRepository.deleteAllByEmail(pendiente.getEmail());
    } else if (donanteExistenteOpt.isEmpty()) {
      DonantePostDto emptyDto =
          new DonantePostDto(null, null, null, null, null, null, null, null, null);
      this.createDonante(event.id(), emptyDto);
    }
  }

  private record FilaImportada(Donante donante, String email, String telefono) {
  }

  private record ActualizacionDonante(Donante donante, String email, String telefono) {
  }

  private record ResultadoLote(int actualizados, int encolados) {
  }
}

package com.donatrack.serviciodonaciones.services.implem;

import com.donatrack.serviciodonaciones.domain.donaciones.Bien;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionEntrante;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.donaciones.SegmentadorDonaciones;
import com.donatrack.serviciodonaciones.domain.donantes.Donante;
import com.donatrack.serviciodonaciones.dtos.donacionEntrante.DonacionEntranteDto;
import com.donatrack.serviciodonaciones.dtos.donacionEntrante.DonacionEntrantePostDto;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaDto;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaQuery;
import com.donatrack.serviciodonaciones.dtos.donantes.DonanteDto;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicion;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicionDto;
import com.donatrack.serviciodonaciones.events.DonacionCreadaEvent;
import com.donatrack.serviciodonaciones.exceptions.DonacionNullException;
import com.donatrack.serviciodonaciones.exceptions.DonanteNullException;
import com.donatrack.serviciodonaciones.exceptions.InvalidTransitionException;
import com.donatrack.serviciodonaciones.exceptions.SubcategoriaNullException;
import com.donatrack.serviciodonaciones.mappers.BienMapper;
import com.donatrack.serviciodonaciones.mappers.DonacionEntranteMapper;
import com.donatrack.serviciodonaciones.mappers.DonacionSegmentadaMapper;
import com.donatrack.serviciodonaciones.mappers.DonanteMapper;
import com.donatrack.serviciodonaciones.repositories.DonacionEntranteRepository;
import com.donatrack.serviciodonaciones.repositories.DonacionSegmentadaRepository;
import com.donatrack.serviciodonaciones.repositories.DonanteRepository;
import com.donatrack.serviciodonaciones.repositories.SubcategoriaRepository;
import com.donatrack.serviciodonaciones.services.DonacionService;
import com.donatrack.serviciodonaciones.services.ObjectStorageService;
import com.donatrack.serviciodonaciones.services.strategies.TransicionStrategy;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class DonacionServiceImplem implements DonacionService
{
  private final DonacionEntranteRepository donacionEntranteRepository;
  private final DonacionSegmentadaRepository donacionSegmentadaRepository;
  private final DonanteRepository donanteRepository;
  private final SegmentadorDonaciones segmentadorDonaciones;
  private final SubcategoriaRepository subcategoriaRepository;
  private final BienMapper bienMapper;
  private final DonacionEntranteMapper donacionEntranteMapper;
  private final Map<ComandoTransicion, TransicionStrategy> transicionStrategyMap;
  private final DonacionSegmentadaMapper donacionSegmentadaMapper;
  private final DonanteMapper donanteMapper;
  private final ApplicationEventPublisher eventPublisher;
  private final ObjectStorageService objectStorageService;

  @SuppressFBWarnings("EI_EXPOSE_REP2")
  public DonacionServiceImplem(DonacionEntranteRepository donacionEntranteRepository,
                               DonacionSegmentadaRepository donacionSegmentadaRepository,
                               DonanteRepository donanteRepository,
                               SubcategoriaRepository subcategoriaRepository,
                               SegmentadorDonaciones segmentadorDonaciones,
                               BienMapper bienMapper, DonacionEntranteMapper donacionEntranteMapper,
                               List<TransicionStrategy> strategies, DonacionSegmentadaMapper donacionSegmentadaMapper,
                               DonanteMapper donanteMapper, ApplicationEventPublisher eventPublisher)
  {
    this(
        donacionEntranteRepository,
        donacionSegmentadaRepository,
        donanteRepository,
        subcategoriaRepository,
        segmentadorDonaciones,
        bienMapper,
        donacionEntranteMapper,
        strategies,
        donacionSegmentadaMapper,
        donanteMapper,
        eventPublisher,
        null);
  }

  @Autowired
  @SuppressFBWarnings("EI_EXPOSE_REP2")
  public DonacionServiceImplem(DonacionEntranteRepository donacionEntranteRepository,
                               DonacionSegmentadaRepository donacionSegmentadaRepository,
                               DonanteRepository donanteRepository,
                               SubcategoriaRepository subcategoriaRepository,
                               SegmentadorDonaciones segmentadorDonaciones,
                               BienMapper bienMapper, DonacionEntranteMapper donacionEntranteMapper,
                               List<TransicionStrategy> strategies, DonacionSegmentadaMapper donacionSegmentadaMapper,
                               DonanteMapper donanteMapper, ApplicationEventPublisher eventPublisher,
                               ObjectStorageService objectStorageService)
  {
    this.donacionEntranteRepository = donacionEntranteRepository;
    this.donacionSegmentadaRepository = donacionSegmentadaRepository;
    this.donanteRepository = donanteRepository;
    this.subcategoriaRepository = subcategoriaRepository;
    this.segmentadorDonaciones = segmentadorDonaciones;
    this.bienMapper = bienMapper;
    this.donacionEntranteMapper = donacionEntranteMapper;
    this.transicionStrategyMap = strategies.stream().collect(Collectors.toMap(
        TransicionStrategy::getComando,
        elem -> elem
    ));
    this.donacionSegmentadaMapper = donacionSegmentadaMapper;
    this.donanteMapper = donanteMapper;
    this.eventPublisher = eventPublisher;
    this.objectStorageService = objectStorageService;
  }

  @Override
  public DonacionEntranteDto createDonacion(DonacionEntrantePostDto dto)
  {
    var donante = donanteRepository.findById(dto.getDonanteId())
        .orElseThrow(() -> new DonanteNullException("El donante no fue encontrado"));

    List<Bien> bienes = dto.getBienes().stream().map(
            b -> {
              var subcategoria = this.subcategoriaRepository.findByNombre(b.getSubcategoria());
              if (subcategoria == null) {
                String nombre = b.getSubcategoria();
                String mensaje = (nombre == null || nombre.isBlank())
                    ? "La subcategoría es obligatoria."
                    : "La subcategoría '" + nombre + "' no existe.";
                throw new SubcategoriaNullException(mensaje);
              }

              return this.bienMapper.bienPostDtoToBien(b, subcategoria);
            })
        .collect(Collectors.toList());

    almacenarFotosEnParalelo(bienes);

    var donacionesSegmentadas = this.segmentadorDonaciones.crearDonacionesSegmentadas(
        bienes, donante, dto.getDescripcion()
    );

    donacionSegmentadaRepository.saveAll(donacionesSegmentadas);

    var donacionEntrante = new DonacionEntrante(donante, dto.getDescripcion(), donacionesSegmentadas);
    var nuevaDonacion = donacionEntranteRepository.save(donacionEntrante);

    donacionesSegmentadas.forEach(d -> {
      String nombreCategoria = (d.getSubcategoria() != null && d.getSubcategoria().getCategoria() != null)
          ? d.getSubcategoria().getCategoria().getNombre()
          : null;
      var evento = new DonacionCreadaEvent(d.getId(), donante.getId(),
          nombreCategoria, d.cantidad(), d.getFechaIngreso());
      this.eventPublisher.publishEvent(evento);
    });

    return this.donacionEntranteMapper.donacionEntranteToDonacionEntranteDto(nuevaDonacion);
  }

  private void almacenarFotosEnParalelo(List<Bien> bienes)
  {
    if (this.objectStorageService == null || bienes == null || bienes.isEmpty()) {
      return;
    }
    List<Bien> bienesConFoto = bienes.stream()
        .filter(bien -> bien.getFoto() != null && !bien.getFoto().isBlank())
        .toList();
    if (bienesConFoto.isEmpty()) {
      return;
    }
    if (bienesConFoto.size() == 1) {
      Bien unico = bienesConFoto.get(0);
      unico.actualizarFoto(
          this.objectStorageService.almacenarImagen(unico.getFoto(), "donaciones"));
      return;
    }

    try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
      List<CompletableFuture<Void>> tareas = bienesConFoto.stream()
          .map(bien -> CompletableFuture.runAsync(() -> {
            String url = this.objectStorageService.almacenarImagen(bien.getFoto(), "donaciones");
            bien.actualizarFoto(url);
          }, executor))
          .toList();
      CompletableFuture.allOf(tareas.toArray(CompletableFuture[]::new)).join();
    } catch (CompletionException ex) {
      Throwable causa = ex.getCause();
      if (causa instanceof RuntimeException runtimeException) {
        throw runtimeException;
      }
      throw ex;
    }
  }

  @Override
  public DonacionEntranteDto getDonacion(Long id)
  {
    var donacion = this.donacionEntranteRepository.findById(id)
        .orElseThrow(() -> new DonacionNullException("La donacion no fue encontrada"));

    return this.donacionEntranteMapper.donacionEntranteToDonacionEntranteDto(donacion);
  }

  @Override
  @Transactional(readOnly = true)
  public DonacionSegmentadaDto getDonacionSegmentadaById(Long id)
  {
    if (id == null) {
      throw new DonacionNullException("La donación segmentada no fue encontrada");
    }
    DonacionSegmentada donacion = this.donacionSegmentadaRepository.findById(id)
        .orElseThrow(() -> new DonacionNullException("La donación segmentada no fue encontrada"));
    DonacionEntrante entrante = this.donacionEntranteRepository
        .findByDonacionSegmentadaId(id)
        .orElse(null);
    DonanteDto donanteDto = (entrante != null && entrante.getDonante() != null)
        ? this.donanteMapper.donanteToDonanteDto(entrante.getDonante())
        : null;
    String descripcion = entrante != null ? entrante.getDescripcion() : null;
    return this.donacionSegmentadaMapper.donacionSegmentadaToDonacionSegmentadaDto(
        donacion,
        donanteDto,
        descripcion);
  }

  @Override
  @Transactional
  public DonacionSegmentadaDto changeDonacionState(Long id, ComandoTransicionDto comandoTransicion)
  {
    var donacionSegmentada = this.donacionSegmentadaRepository.findById(id)
        .orElseThrow(() -> new DonacionNullException("La donacion no fue encontrada"));

    var strategy = this.transicionStrategyMap.get(comandoTransicion.getAccion());

    if (strategy == null)
      throw new InvalidTransitionException("The transition does not exist");

    strategy.ejecutar(donacionSegmentada, comandoTransicion);
    donacionSegmentadaRepository.save(donacionSegmentada);

    DonacionEntrante entrante = donacionEntranteRepository.findByDonacionSegmentadaId(id).orElse(null);

    DonanteDto donanteDto = entrante != null ? donanteMapper.donanteToDonanteDto(entrante.getDonante()) : null;
    String descripcion = entrante != null ? entrante.getDescripcion() : null;

    return this.donacionSegmentadaMapper.donacionSegmentadaToDonacionSegmentadaDto(
        donacionSegmentada,
        donanteDto,
        descripcion
    );
  }

  @Override
  public Page<DonacionSegmentadaDto> getDonacionesSegmentadas(DonacionSegmentadaQuery query)
  {
    int pageNumber = query.getPage() != null && query.getPage() > 0 ? query.getPage() - 1 : 0;
    int pageSize = query.getSize() != null && query.getSize() > 0 ? query.getSize() : 10;
    Pageable pageable = PageRequest.of(pageNumber, pageSize);

    return this.donacionEntranteRepository.findSegmentadasConFiltros(query, pageable)
        .map(row -> {
          DonacionSegmentada ds = (DonacionSegmentada) row[0];
          Donante donante = (Donante) row[1];
          String descripcion = (String) row[2];

          DonanteDto donanteDto = donanteMapper.donanteToDonanteDto(donante);
          return donacionSegmentadaMapper.donacionSegmentadaToDonacionSegmentadaDto(ds, donanteDto, descripcion);
        });
  }

  @Override
  public List<DonacionSegmentadaDto> getDonacionesByDonanteId(Long donanteId)
  {
    return this.donacionEntranteRepository.findAll().stream()
        .filter(de -> de.getDonante() != null && Objects.equals(de.getDonante().getId(), donanteId))
        .flatMap(de -> {
          DonanteDto donanteDto = donanteMapper.donanteToDonanteDto(de.getDonante());
          return de.getDonacionesSegmentadas().stream()
              .map(ds -> donacionSegmentadaMapper.donacionSegmentadaToDonacionSegmentadaDto(ds, donanteDto,
                  de.getDescripcion()));
        }).toList();
  }

  @Override
  public DonacionEntranteDto deleteDonacionEntrante(Long id)
  {
    var donacion = this.donacionEntranteRepository.findById(id)
        .orElseThrow(() -> new DonacionNullException("La donacion no fue encontrada"));

    this.donacionEntranteRepository.deleteById(id);

    return this.donacionEntranteMapper.donacionEntranteToDonacionEntranteDto(donacion);
  }
}

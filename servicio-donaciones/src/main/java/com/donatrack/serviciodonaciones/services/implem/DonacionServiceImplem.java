package com.donatrack.serviciodonaciones.services.implem;

import com.donatrack.serviciodonaciones.domain.donaciones.Bien;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionEntrante;
import com.donatrack.serviciodonaciones.domain.donaciones.SegmentadorDonaciones;
import com.donatrack.serviciodonaciones.dtos.donacionEntrante.DonacionEntranteDto;
import com.donatrack.serviciodonaciones.dtos.donacionEntrante.DonacionEntrantePostDto;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaDto;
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
import com.donatrack.serviciodonaciones.repositories.DonacionRepository;
import com.donatrack.serviciodonaciones.repositories.DonanteRepository;
import com.donatrack.serviciodonaciones.repositories.SubcategoriaRepository;
import com.donatrack.serviciodonaciones.services.DonacionService;
import com.donatrack.serviciodonaciones.services.strategies.TransicionStrategy;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Transactional
public class DonacionServiceImplem implements DonacionService
{
  private final DonacionRepository donacionRepository;
  private final DonanteRepository donanteRepository;
  private final SegmentadorDonaciones factoryDonacion;
  private final SubcategoriaRepository subcategoriaRepository;
  private final BienMapper bienMapper;
  private final DonacionEntranteMapper donacionEntranteMapper;
  private final Map<ComandoTransicion, TransicionStrategy> transicionStrategyMap;
  private final DonacionSegmentadaMapper donacionSegmentadaMapper;
  private final DonanteMapper donanteMapper;
  private final ApplicationEventPublisher eventPublisher;

  @SuppressFBWarnings("EI_EXPOSE_REP2")
  public DonacionServiceImplem(DonacionRepository donacionRepository, DonanteRepository donanteRepository,
                               SubcategoriaRepository subcategoriaRepository, SegmentadorDonaciones factoryDonacion,
                               BienMapper bienMapper, DonacionEntranteMapper donacionEntranteMapper,
                               List<TransicionStrategy> strategies, DonacionSegmentadaMapper donacionSegmentadaMapper,
                               DonanteMapper donanteMapper, ApplicationEventPublisher eventPublisher)
  {
    this.donacionRepository = donacionRepository;
    this.donanteRepository = donanteRepository;
    this.subcategoriaRepository = subcategoriaRepository;
    this.factoryDonacion = factoryDonacion;
    this.bienMapper = bienMapper;
    this.donacionEntranteMapper = donacionEntranteMapper;
    this.transicionStrategyMap = strategies.stream().collect(Collectors.toMap(
        TransicionStrategy::getComando,
        elem -> elem
    ));
    this.donacionSegmentadaMapper = donacionSegmentadaMapper;
    this.donanteMapper = donanteMapper;
    this.eventPublisher = eventPublisher;
  }

  @Override
  public DonacionEntranteDto createDonacion(DonacionEntrantePostDto dto)
  {
    var donante = donanteRepository.getDonante(dto.getDonanteId());

    if (donante == null)
      throw new DonanteNullException("The Donante was not found");

    List<Bien> bienes = dto.getBienes().stream().map(
            b -> {
              var subcategoria = this.subcategoriaRepository.getSubcategoria(b.getSubcategoria());
              if (subcategoria == null)
                throw new SubcategoriaNullException("The subcategory cannot be null");

              return this.bienMapper.bienPostDtoToBien(b, subcategoria);
            })
        .toList();

    var donacionesSegmentadas = this.factoryDonacion.crearDonacionesSegmentadas(
        bienes, donante, dto.getDescripcion()
    );

    var donacionEntrante = new DonacionEntrante(donante, dto.getDescripcion(), donacionesSegmentadas);
    var nuevaDonacion = donacionRepository.createDonacion(donacionEntrante);

    donacionRepository.createDonacionSegmentada(donacionesSegmentadas);

    donacionesSegmentadas.forEach(d -> {
      var evento = new DonacionCreadaEvent(d.getId(), donante.getId(),
          d.getSubcategoria().getCategoria().getNombre(), d.cantidad(), d.getFechaIngreso());
      this.eventPublisher.publishEvent(evento);
    });

    return this.donacionEntranteMapper.donacionEntranteToDonacionEntranteDto(nuevaDonacion);
  }

  @Override
  public DonacionEntranteDto getDonacion(Long id)
  {
    var donacion = this.donacionRepository.getDonacion(id);

    if (donacion == null)
      throw new DonacionNullException("The Donacion was not found");

    return this.donacionEntranteMapper.donacionEntranteToDonacionEntranteDto(donacion);
  }

  @Override
  public DonacionSegmentadaDto changeDonacionState(Long id, ComandoTransicionDto comandoTransicion)
  {
    var donacionSegmentada = this.donacionRepository.getDonacionSegmentada(id);

    if (donacionSegmentada == null)
      throw new DonacionNullException("The Donacion was not found");

    var strategy = this.transicionStrategyMap.get(comandoTransicion.getAccion());

    if (strategy == null)
      throw new InvalidTransitionException("The transition does not exist");

    strategy.ejecutar(donacionSegmentada, comandoTransicion);

    DonacionEntrante entrante = donacionRepository.getDonaciones().stream()
        .filter(de -> de.getDonacionesSegmentadas().contains(donacionSegmentada))
        .findFirst().orElse(null);

    DonanteDto donanteDto = entrante != null ? donanteMapper.donanteToDonanteDto(entrante.getDonante()) : null;
    String descripcion = entrante != null ? entrante.getDescripcion() : null;

    return this.donacionSegmentadaMapper.donacionSegmentadaToDonacionSegmentadaDto(donacionSegmentada, donanteDto, descripcion);
  }

  @Override
  public List<DonacionSegmentadaDto> getDonacionesSegmentadas()
  {
    return this.donacionRepository.getDonaciones().stream()
        .flatMap(de -> {
          DonanteDto donanteDto = donanteMapper.donanteToDonanteDto(de.getDonante());
          return de.getDonacionesSegmentadas().stream()
              .map(ds -> donacionSegmentadaMapper.donacionSegmentadaToDonacionSegmentadaDto(ds, donanteDto, de.getDescripcion()));
        }).toList();
  }

  @Override
  public List<DonacionSegmentadaDto> getDonacionesByDonanteId(Long donanteId)
  {
    return this.donacionRepository.getDonaciones().stream()
        .filter(de -> de.getDonante() != null && Objects.equals(de.getDonante().getId(), donanteId))
        .flatMap(de -> {
          DonanteDto donanteDto = donanteMapper.donanteToDonanteDto(de.getDonante());
          return de.getDonacionesSegmentadas().stream()
              .map(ds -> donacionSegmentadaMapper.donacionSegmentadaToDonacionSegmentadaDto(ds, donanteDto, de.getDescripcion()));
        }).toList();
  }

  @Override
  public DonacionEntranteDto deleteDonacionEntrante(Long id)
  {
    var donacion = this.donacionRepository.getDonacion(id);

    if (donacion == null)
      throw new DonacionNullException("The Donacion cannot be eliminated if it does not exist");

    donacion.getDonacionesSegmentadas().forEach(ds -> this.donacionRepository.deleteDonacionSegmentada(ds.getId()));
    this.donacionRepository.deleteDonacionEntrante(id);

    return this.donacionEntranteMapper.donacionEntranteToDonacionEntranteDto(donacion);
  }
}

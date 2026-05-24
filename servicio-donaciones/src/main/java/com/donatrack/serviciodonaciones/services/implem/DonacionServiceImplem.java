package com.donatrack.serviciodonaciones.services.implem;

import com.donatrack.serviciodonaciones.clients.IncentivosClient;
import com.donatrack.serviciodonaciones.domain.donaciones.FactoryDonacion;
import com.donatrack.serviciodonaciones.dtos.donacionEntrante.DonacionEntranteDto;
import com.donatrack.serviciodonaciones.dtos.donacionEntrante.DonacionEntrantePostDto;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaDto;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicion;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicionDto;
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
import com.donatrack.serviciodonaciones.repositories.EntidadBeneficiariaRepository;
import com.donatrack.serviciodonaciones.repositories.SubcategoriaRepository;
import com.donatrack.serviciodonaciones.services.DonacionService;
import com.donatrack.serviciodonaciones.services.strategies.TransicionStrategy;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DonacionServiceImplem implements DonacionService
{
  private final DonacionRepository donacionRepository;
  private final DonanteRepository donanteRepository;
  private final FactoryDonacion factoryDonacion;
  private final SubcategoriaRepository subcategoriaRepository;
  private final BienMapper bienMapper;
  private final DonacionEntranteMapper donacionEntranteMapper;
  private final Map<ComandoTransicion, TransicionStrategy> transicionStrategyMap;
  private final DonacionSegmentadaMapper donacionSegmentadaMapper;
  private final DonanteMapper donanteMapper;
  private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;
  private final IncentivosClient incentivosClient;

  @SuppressFBWarnings("EI_EXPOSE_REP2")
  public DonacionServiceImplem(DonacionRepository donacionRepository, DonanteRepository donanteRepository,
                               SubcategoriaRepository subcategoriaRepository, FactoryDonacion factoryDonacion,
                               BienMapper bienMapper, DonacionEntranteMapper donacionEntranteMapper,
                               List<TransicionStrategy> strategies, DonacionSegmentadaMapper donacionSegmentadaMapper,
                               DonanteMapper donanteMapper, EntidadBeneficiariaRepository entidadBeneficiariaRepository,
                               IncentivosClient incentivosClient)
  {
    this.donacionRepository = donacionRepository;
    this.donanteRepository = donanteRepository;
    this.subcategoriaRepository = subcategoriaRepository;
    this.entidadBeneficiariaRepository = entidadBeneficiariaRepository;
    this.factoryDonacion = factoryDonacion;
    this.bienMapper = bienMapper;
    this.donacionEntranteMapper = donacionEntranteMapper;
    this.transicionStrategyMap = strategies.stream().collect(Collectors.toMap(
        TransicionStrategy::getComando,
        elem -> elem
    ));
    this.donacionSegmentadaMapper = donacionSegmentadaMapper;
    this.donanteMapper = donanteMapper;
    this.incentivosClient = incentivosClient;
  }

  @Override
  public DonacionEntranteDto createDonacion(DonacionEntrantePostDto dto)
  {
    var donante = donanteRepository.getDonante(dto.getDonanteId());

    if (donante == null)
      throw new DonanteNullException("The Donante was not found");

    var donacionEntrante = this.donacionEntranteMapper.donacionEntrantePostDtoToDonacionEntrante(dto, donante,
        dto.getBienes().stream().map(
                b -> {
                  var subcategoria = this.subcategoriaRepository.getSubcategoria(b.getSubcategoria());
                  if (subcategoria == null)
                    throw new SubcategoriaNullException("The subcategory cannot be null");

                  return this.bienMapper.bienPostDtoToBien(b, subcategoria);
                })
            .toList()
    );

    var nuevaDonacion = donacionRepository.createDonacion(donacionEntrante);

    var donacionesSegmentadas = this.factoryDonacion.crearDonacionesSegmentadas(
        nuevaDonacion.getBienes(), nuevaDonacion.getDonante(), nuevaDonacion.getDescripcion()
    );

    donacionRepository.createDonacionSegmentada(donacionesSegmentadas);

    donacionesSegmentadas.forEach(d -> this.incentivosClient.notifyCreatedDonacion(d.getId(), donante.getId(),
        d.getSubcategoria().getCategoria().getNombre(), d.cantidad(), d.getFechaIngreso())
    );

    var donanteDto = donanteMapper.donanteToDonanteDto(donante);

    return this.donacionEntranteMapper.donacionEntranteToDonacionEntranteDto(nuevaDonacion, donanteDto,
        nuevaDonacion.getBienes().stream().map(
            this.bienMapper::bienToBienDto).toList()
    );
  }

  @Override
  public DonacionEntranteDto getDonacion(Long id)
  {
    var donacion = this.donacionRepository.getDonacion(id);

    if (donacion == null)
      throw new DonacionNullException("The Donacion was not found");

    var donanteDto = donanteMapper.donanteToDonanteDto(donacion.getDonante());

    return this.donacionEntranteMapper.donacionEntranteToDonacionEntranteDto(donacion, donanteDto,
        donacion.getBienes().stream().map(
            this.bienMapper::bienToBienDto).toList()
    );
  }

  @Override
  public DonacionSegmentadaDto changeDonacionState(Long id, ComandoTransicionDto comandoTransicion)
  {
    var donacion = this.donacionRepository.getDonacionSegmentada(id);

    if (donacion == null)
      throw new DonacionNullException("The Donacion was not found");

    var strategy = this.transicionStrategyMap.get(comandoTransicion.getAccion());

    if (strategy == null)
      throw new InvalidTransitionException("The transition does not exist");

    strategy.ejecutar(donacion, comandoTransicion);

    return this.donacionSegmentadaMapper.donacionSegmentadaToDonacionSegmentadaDto(donacion);
  }

  @Override
  public List<DonacionSegmentadaDto> getDonacionesSegmentadas()
  {
    var donacionesSegmentadas = this.donacionRepository.getDonacionesSegmentadas();

    return donacionesSegmentadas.stream()
        .map(this.donacionSegmentadaMapper::donacionSegmentadaToDonacionSegmentadaDto).toList();
  }

  @Override
  public DonacionSegmentadaDto confirmarAsignacion(Long id, Long entidadId)
  {
    var donacion = this.donacionRepository.confirmarAsignacion(id);

    this.entidadBeneficiariaRepository.confirmarAsignacion(id, donacion);

    return this.donacionSegmentadaMapper.donacionSegmentadaToDonacionSegmentadaDto(donacion);
  }

  @Override
  public DonacionEntranteDto deleteDonacionEntrante(Long id)
  {
    var donacion = this.donacionRepository.deleteDonacionEntrante(id);

    if (donacion == null)
      throw new DonacionNullException("The Donacion cannot be eliminated if it does not exist");

    donacion.getSegmentadasIds().forEach(this.donacionRepository::deleteDonacionSegmentada);

    var donanteDto = this.donanteMapper.donanteToDonanteDto(donacion.getDonante());
    var bienesDto = donacion.getBienes().stream().map(this.bienMapper::bienToBienDto).toList();

    return this.donacionEntranteMapper.donacionEntranteToDonacionEntranteDto(donacion, donanteDto, bienesDto);
  }
}

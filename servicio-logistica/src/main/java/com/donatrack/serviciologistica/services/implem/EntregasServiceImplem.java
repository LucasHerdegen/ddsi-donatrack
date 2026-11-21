package com.donatrack.serviciologistica.services.implem;

import com.donatrack.serviciologistica.config.Deposito;
import com.donatrack.serviciologistica.domain.entregas.Bien;
import com.donatrack.serviciologistica.domain.entregas.Entrega;
import com.donatrack.serviciologistica.domain.entregas.EntregaDiaria;
import com.donatrack.serviciologistica.domain.entregas.Parada;
import com.donatrack.serviciologistica.domain.entregas.estados.TipoEstado;
import com.donatrack.serviciologistica.dtos.donaciones.DonacionAsignadaRequest;
import com.donatrack.serviciologistica.dtos.entregas.EntregaConfirmadaDto;
import com.donatrack.serviciologistica.dtos.entregas.EntregaDto;
import com.donatrack.serviciologistica.dtos.rutas.ParadaRutaDto;
import com.donatrack.serviciologistica.dtos.rutas.PuntoDto;
import com.donatrack.serviciologistica.dtos.rutas.RutaDiariaDto;
import com.donatrack.serviciologistica.events.EntregaConfirmadaEvent;
import com.donatrack.serviciologistica.events.EntregaFallidaEvent;
import com.donatrack.serviciologistica.events.EntregaIniciadaEvent;
import com.donatrack.serviciologistica.exceptions.EntregaNullException;
import com.donatrack.serviciologistica.mappers.EntregasMapper;
import com.donatrack.serviciologistica.repositories.EntregasRepository;
import com.donatrack.serviciologistica.services.EntregasService;
import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@RequiredArgsConstructor
@Service
public class EntregasServiceImplem implements EntregasService
{
  private final EntregasRepository entregasRepository;
  private final EntregasMapper entregasMapper;
  private final ApplicationEventPublisher eventPublisher;
  private final PublicadorService publicadorService;

  @Override
  public void crearEntregaConDonacion(DonacionAsignadaRequest donacion) {
    List<Bien> bienes = donacion.bienes().stream().map(b -> new Bien(b.getDescripcion(), "", b.getMagnitud(), b.getCantidad())).toList();

    Entrega entrega = new Entrega(
            donacion.donacionId(),
            donacion.donacionId(),
            bienes,
            donacion.destino(),
            donacion.latitud(),
            donacion.longitud(),
            donacion.pesoKg(),
            donacion.volumenM3(),
            donacion.entidadBeneficiriaId()
            );

    this.entregasRepository.guardarEntrega(entrega);
  }

  @Override
  public void empezarTraslado(ObjectId entregaDiariaId)
  {
    var entregaDiaria = this.entregasRepository.getEntregaDiaria(entregaDiariaId);

    if (entregaDiaria == null)
      throw new EntregaNullException("The EntregaDiaria with ID " + entregaDiariaId + " was not found");

    entregaDiaria.getEntregas().forEach(e -> {
      e.pasarSiguienteEstado(TipoEstado.EN_TRASLADO);
      this.entregasRepository.guardarEntrega(e);
      this.eventPublisher.publishEvent(new EntregaIniciadaEvent(e.getId()));
      publicadorService.publicarDonacionEnTraslado(e.getId());
    });

  }

  @Override
  public EntregaDto cargarFotos(Long entregaId, EntregaConfirmadaDto entregaConfirmadaDto)
  {
    var entrega = this.entregasRepository.getEntrega(entregaId);

    if (entrega == null)
      throw new EntregaNullException("The Entrega with ID " + entregaId + " was not found");

    entrega.pasarSiguienteEstado(TipoEstado.ENTREGADA);
    entrega.agregarFotos(entregaConfirmadaDto.getFotos());
    entrega.setFechaEntregada(LocalDate.now());

    this.entregasRepository.guardarEntrega(entrega);

    this.eventPublisher.publishEvent(new EntregaConfirmadaEvent(entregaId, entregaConfirmadaDto.getFotos()));
    this.publicadorService.publicarDonacionEntregada(entregaId);

    return this.entregasMapper.entregaToEntregaDto(entrega);
  }

  @Override
  public List<EntregaDto> obtenerEntregasPorEstado(TipoEstado tipoEstado)
  {
    return this.entregasRepository.getEntregas(e -> e.getTipoEstado() == tipoEstado)
        .stream()
        .map(this.entregasMapper::entregaToEntregaDto)
        .toList();
  }

  @Override
  public List<RutaDiariaDto> obtenerRutasDiarias(LocalDate fecha)
  {
    PuntoDto deposito = new PuntoDto(Deposito.LATITUD, Deposito.LONGITUD);

    return this.entregasRepository.getEntregasDiarias(fecha).stream()
        .filter(ed -> ed != null && ed.getCamion() != null && ed.getCamion().getId() != null)
        .map(ed -> toRutaDiariaDto(ed, deposito))
        .toList();
  }

  private RutaDiariaDto toRutaDiariaDto(EntregaDiaria entregaDiaria, PuntoDto deposito)
  {
    List<ParadaRutaDto> paradas = entregaDiaria.getParadas().stream()
        .filter(p -> p != null && p.getEntrega() != null)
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

  @Override
  public EntregaDto registrarFalla(Long entregaId, String motivo)
  {
    var entrega = this.entregasRepository.getEntrega(entregaId);

    if (entrega == null)
      throw new EntregaNullException("The Entrega with ID " + entregaId + " was not found");

    entrega.pasarSiguienteEstado(TipoEstado.NO_RECIBIDA);

    this.entregasRepository.guardarEntrega(entrega);

    this.eventPublisher.publishEvent(new EntregaFallidaEvent(entregaId, motivo));
    this.publicadorService.publicarDonacionFallida(entregaId, motivo);

    return this.entregasMapper.entregaToEntregaDto(entrega);
  }

  @Override
  public EntregaDto regresarDeposito(Long entregaId)
  {
    var entrega = this.entregasRepository.getEntrega(entregaId);

    if (entrega == null)
      throw new EntregaNullException("The Entrega with ID " + entregaId + " was not found");

    entrega.pasarSiguienteEstado(TipoEstado.PENDIENTE);

    this.entregasRepository.guardarEntrega(entrega);

    this.publicadorService.publicarDonacionEnDeposito(entregaId);

    return this.entregasMapper.entregaToEntregaDto(entrega);
  }
}

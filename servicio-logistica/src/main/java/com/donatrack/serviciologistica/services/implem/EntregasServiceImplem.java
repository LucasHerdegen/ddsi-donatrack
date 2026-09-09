package com.donatrack.serviciologistica.services.implem;

import com.donatrack.serviciologistica.domain.entregas.estados.TipoEstado;
import com.donatrack.serviciologistica.dtos.entregas.EntregaConfirmadaDto;
import com.donatrack.serviciologistica.dtos.entregas.EntregaDto;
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

import java.util.List;

@RequiredArgsConstructor
@Service
public class EntregasServiceImplem implements EntregasService
{
  private final EntregasRepository entregasRepository;
  private final EntregasMapper entregasMapper;
  private final ApplicationEventPublisher eventPublisher;

  @Override
  public void empezarTraslado(ObjectId entregaDiariaId)
  {
    var entregaDiaria = this.entregasRepository.getEntregaDiaria(entregaDiariaId);

    if (entregaDiaria == null)
      throw new EntregaNullException("The EntregaDiaria with ID " + entregaDiariaId + " was not found");

    entregaDiaria.getEntregas().forEach(e -> {
      e.pasarSiguienteEstado(TipoEstado.EN_TRASLADO);
      this.eventPublisher.publishEvent(new EntregaIniciadaEvent(e.getId()));
    });
  }

  @Override
  public EntregaDto cargarFotos(ObjectId entregaId, EntregaConfirmadaDto entregaConfirmadaDto)
  {
    var entrega = this.entregasRepository.getEntrega(entregaId);

    if (entrega == null)
      throw new EntregaNullException("The Entrega with ID " + entregaId + " was not found");

    entrega.pasarSiguienteEstado(TipoEstado.ENTREGADA);
    entrega.agregarFotos(entregaConfirmadaDto.getFotos());

    this.eventPublisher.publishEvent(new EntregaConfirmadaEvent(entregaId, entregaConfirmadaDto.getFotos()));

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
  public EntregaDto registrarFalla(ObjectId entregaId)
  {
    var entrega = this.entregasRepository.getEntrega(entregaId);

    if (entrega == null)
      throw new EntregaNullException("The Entrega with ID " + entregaId + " was not found");

    entrega.pasarSiguienteEstado(TipoEstado.NO_RECIBIDA);

    this.eventPublisher.publishEvent(new EntregaFallidaEvent(entregaId));

    return this.entregasMapper.entregaToEntregaDto(entrega);
  }

  @Override
  public EntregaDto regresarDeposito(ObjectId entregaId)
  {
    var entrega = this.entregasRepository.getEntrega(entregaId);

    if (entrega == null)
      throw new EntregaNullException("The Entrega with ID " + entregaId + " was not found");

    entrega.pasarSiguienteEstado(TipoEstado.PENDIENTE);

    return this.entregasMapper.entregaToEntregaDto(entrega);
  }
}
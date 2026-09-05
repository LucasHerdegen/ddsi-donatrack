package com.donatrack.serviciodonaciones.services.strategies;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.states.EstadosDonacion;
import com.donatrack.serviciodonaciones.domain.states.TipoEstadoDonacion;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicion;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicionDto;
import com.donatrack.serviciodonaciones.exceptions.EntidadBeneficiariaNullException;
import com.donatrack.serviciodonaciones.exceptions.InvalidTransitionException;
import com.donatrack.serviciodonaciones.repositories.EntidadBeneficiariaRepository;
import com.donatrack.serviciodonaciones.repositories.DonacionEntranteRepository;
import com.donatrack.serviciodonaciones.events.DonacionAsignadaEvent;
import org.springframework.context.ApplicationEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class AsignarStrategy implements TransicionStrategy
{
  private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;
  private final DonacionEntranteRepository donacionEntranteRepository;
  private final ApplicationEventPublisher eventPublisher;

  @Override
  public void ejecutar(DonacionSegmentada donacion, ComandoTransicionDto comandoTransicion)
  {
    if (comandoTransicion.getEntidadBeneficiariaId() == null)
      throw new InvalidTransitionException("The entidadBeneficiariaId is required for assignment");

    var entidad = this.entidadBeneficiariaRepository.findById(comandoTransicion.getEntidadBeneficiariaId()).orElse(null);

    if (entidad == null)
      throw new EntidadBeneficiariaNullException("The EntidadBeneficiaria was not found");

    donacion.setEntidadBeneficiaria(entidad);
    EstadosDonacion.getEstado(donacion.getTipoEstado()).pasarEstado(donacion, TipoEstadoDonacion.ASIGNACION_REALIZADA);

    var entrante = donacionEntranteRepository.findByDonacionSegmentadaId(donacion.getId()).orElse(null);
    var donanteId = entrante != null ? entrante.getDonante().getId() : null;

    var evento = new DonacionAsignadaEvent(donacion.getId(), donanteId, entidad.getId());
    eventPublisher.publishEvent(evento);
  }

  @Override
  public ComandoTransicion getComando()
  {
    return ComandoTransicion.ASIGNAR;
  }
}

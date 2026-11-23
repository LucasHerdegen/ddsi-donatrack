package com.donatrack.serviciodonaciones.services.strategies;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.states.EstadosDonacion;
import com.donatrack.serviciodonaciones.domain.states.TipoEstadoDonacion;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicion;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicionDto;
import com.donatrack.serviciodonaciones.events.DonacionEntregadaEvent;
import com.donatrack.serviciodonaciones.repositories.DonacionEntranteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EntregarStrategy implements TransicionStrategy
{
  private final ApplicationEventPublisher eventPublisher;
  private final DonacionEntranteRepository donacionEntranteRepository;

  @Override
  public void ejecutar(DonacionSegmentada donacion, ComandoTransicionDto comandoTransicion)
  {
    if (donacion.getTipoEstado() == TipoEstadoDonacion.ENTREGADA)
    {
      if (comandoTransicion.getFotos() != null)
      {
        donacion.agregarFotos(comandoTransicion.getFotos());
      }
      return;
    }

    EstadosDonacion.getEstado(donacion.getTipoEstado()).pasarEstado(donacion, TipoEstadoDonacion.ENTREGADA);

    if (comandoTransicion.getFotos() != null)
      donacion.agregarFotos(comandoTransicion.getFotos());

    var entrante = donacionEntranteRepository.findByDonacionSegmentadaId(donacion.getId()).orElse(null);

    var donanteId = entrante != null ? entrante.getDonante().getId() : null;

    var evento = new DonacionEntregadaEvent(donacion.getId(), donanteId,
        donacion.getEntidadBeneficiaria() != null ? donacion.getEntidadBeneficiaria().getId() : null
    );

    eventPublisher.publishEvent(evento);
  }

  @Override
  public ComandoTransicion getComando()
  {
    return ComandoTransicion.ENTREGAR;
  }
}

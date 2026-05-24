package com.donatrack.serviciodonaciones.services.strategies;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicion;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicionDto;
import com.donatrack.serviciodonaciones.events.DonacionEntregadaEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EntregarStrategy implements TransicionStrategy
{
  private final ApplicationEventPublisher eventPublisher;

  @Override
  public void ejecutar(DonacionSegmentada donacion, ComandoTransicionDto comandoTransicion)
  {
    donacion.entregar();

    var evento = new DonacionEntregadaEvent(donacion.getId(), donacion.getDonante().getId(),
        donacion.getEntidadBeneficiaria().getId()
    );

    eventPublisher.publishEvent(evento);
  }

  @Override
  public ComandoTransicion getComando()
  {
    return ComandoTransicion.ENTREGAR;
  }
}

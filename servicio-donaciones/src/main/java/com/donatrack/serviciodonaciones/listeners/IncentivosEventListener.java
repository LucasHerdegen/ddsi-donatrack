package com.donatrack.serviciodonaciones.listeners;

import com.donatrack.serviciodonaciones.clients.IncentivosClient;
import com.donatrack.serviciodonaciones.events.DonacionCreadaEvent;
import com.donatrack.serviciodonaciones.events.DonacionEntregadaEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class IncentivosEventListener
{
  private final IncentivosClient incentivosClient;

  @Async
  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void onDonacionEntregada(DonacionEntregadaEvent event)
  {
    incentivosClient.notifyDonacionEntregada(
        event.getDonanteId(),
        event.getEntidadBeneficiariaId(),
        event.getDonacionId()
    );
  }

  @Async
  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void onDonacionCreada(DonacionCreadaEvent event)
  {
    incentivosClient.notifyCreatedDonacion(
        event.getDonacionId(),
        event.getDonanteId(),
        event.getCategoriaBienes(),
        event.getCantidadItems(),
        event.getFecha()
    );
  }
}
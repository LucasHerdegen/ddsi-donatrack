package com.donatrack.serviciodonaciones.listeners;

import com.donatrack.serviciodonaciones.clients.IncentivosClient;
import com.donatrack.serviciodonaciones.events.DonacionCreadaEvent;
import com.donatrack.serviciodonaciones.events.DonacionEntregadaEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class IncentivosEventListenerTest
{
  @Mock
  private IncentivosClient incentivosClient;

  @InjectMocks
  private IncentivosEventListener eventListener;

  // onDonacionEntregada
  @Test
  void onDonacionEntregada_ShouldCallClient()
  {
    DonacionEntregadaEvent event = new DonacionEntregadaEvent(1L, 2L, 3L);

    eventListener.onDonacionEntregada(event);

    verify(incentivosClient).notifyDonacionEntregada(2L, 3L, 1L);
  }

  // onDonacionCreada
  @Test
  void onDonacionCreada_ShouldCallClient()
  {
    LocalDate now = LocalDate.now();
    DonacionCreadaEvent event = new DonacionCreadaEvent(1L, 2L, "Comida", 5, now);

    eventListener.onDonacionCreada(event);

    verify(incentivosClient).notifyCreatedDonacion(1L, 2L, "Comida", 5, now);
  }
}

package com.donatrack.serviciologistica.listeners;

import com.donatrack.serviciologistica.events.EntregaConfirmadaEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.core.AmqpTemplate;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class DonacionesListenerTest
{
  @Mock
  private AmqpTemplate rabbitTemplate;

  @InjectMocks
  private DonacionesListener donacionesListener;

  @Test
  void notificarConfirmacionADonaciones_ShouldSendRabbitMessage()
  {
    // Arrange
    Long entregaId = 1L;
    List<String> fotos = List.of("url1", "url2");
    EntregaConfirmadaEvent event = new EntregaConfirmadaEvent(entregaId, fotos);

    // Act
    donacionesListener.notificarConfirmacionADonaciones(event);

    // Assert
    verify(rabbitTemplate).convertAndSend(eq("donaciones.topic"), eq("donacion.entregada"),
        eq(Map.of("donacionId", entregaId, "fotos", fotos)));
  }
}

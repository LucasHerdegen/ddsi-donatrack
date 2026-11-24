package com.donatrack.serviciologistica.services;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.donatrack.serviciologistica.config.RabbitMQConfig;
import com.donatrack.serviciologistica.domain.transportes.Camion;
import com.donatrack.serviciologistica.dtos.coordenadas.CoordenadaMensajeDto;
import com.donatrack.serviciologistica.exceptions.CamionNullException;
import com.donatrack.serviciologistica.repositories.CamionRepository;
import com.donatrack.serviciologistica.services.implem.CoordenadaServiceImpl;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.core.AmqpTemplate;

@ExtendWith(MockitoExtension.class)
class CoordenadaServiceImplTest {

  @Mock
  private AmqpTemplate rabbitTemplate;

  @Mock
  private CamionRepository camionRepository;

  @InjectMocks
  private CoordenadaServiceImpl coordenadaService;

  @Test
  @DisplayName("Happy Path: publicar envia coordenada a RabbitMQ cuando el camión existe")
  void publicar_CamionExiste_EnviaARabbitMq() {
    ObjectId camionId = new ObjectId("6520a0000000000000000003");
    Camion camion = new Camion(camionId, 20.0, 3.0, 2000.0, "IJ 789 KL");
    CoordenadaMensajeDto mensaje = new CoordenadaMensajeDto(camionId, -34.48, -58.65);

    when(camionRepository.getCamionPorId(camionId)).thenReturn(camion);

    coordenadaService.publicar(mensaje);

    verify(rabbitTemplate).convertAndSend(
        RabbitMQConfig.EXCHANGE_COORDENADAS,
        RabbitMQConfig.ROUTING_KEY_COORDENADAS,
        mensaje);
  }

  @Test
  @DisplayName("Failing Path: publicar rechaza camión inexistente con CamionNullException")
  void publicar_CamionInexistente_LanzaCamionNullExceptionSinPublicar() {
    ObjectId camionId = new ObjectId("6520a00000000000000000ff");
    CoordenadaMensajeDto mensaje = new CoordenadaMensajeDto(camionId, -34.48, -58.65);

    when(camionRepository.getCamionPorId(camionId)).thenReturn(null);

    assertThatThrownBy(() -> coordenadaService.publicar(mensaje))
        .isInstanceOf(CamionNullException.class)
        .hasMessageContaining(camionId.toHexString());

    verify(rabbitTemplate, never()).convertAndSend(anyString(), anyString(), any(Object.class));
  }
}

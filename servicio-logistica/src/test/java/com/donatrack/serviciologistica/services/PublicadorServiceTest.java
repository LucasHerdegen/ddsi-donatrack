package com.donatrack.serviciologistica.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.donatrack.serviciologistica.services.implem.PublicadorService;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

class PublicadorServiceTest {

  @Test
  @DisplayName("publicarDonacionEntregada envia payload enriquecido con fecha ISO y URLs de fotos")
  @SuppressWarnings("unchecked")
  void publicarDonacionEntregada_EnviaPayloadCompleto() {
    RabbitTemplate rabbitTemplate = mock(RabbitTemplate.class);
    PublicadorService service = new PublicadorService(rabbitTemplate, "donaciones.topic");

    LocalDate fecha = LocalDate.of(2026, 11, 23);
    service.publicarDonacionEntregada(
        11L,
        3L,
        17L,
        20,
        fecha,
        List.of("/api/entregas/11/fotos/0"));

    ArgumentCaptor<Map<String, Object>> captor = ArgumentCaptor.forClass(Map.class);
    verify(rabbitTemplate)
        .convertAndSend(eq("donaciones.topic"), eq("donacion.entregada"), captor.capture());

    Map<String, Object> payload = captor.getValue();
    assertThat(payload).containsEntry("donacionId", 11L);
    assertThat(payload).containsEntry("donanteId", 3L);
    assertThat(payload).containsEntry("entidadBeneficiariaId", 17L);
    assertThat(payload).containsEntry("cantidadItems", 20);
    assertThat(payload).containsEntry("fecha", "2026-11-23");
    assertThat(payload).containsEntry("fotos", List.of("/api/entregas/11/fotos/0"));
  }

  @Test
  @DisplayName("publicarDonacionEnDeposito publica en donaciones.topic con key donacion.devuelta")
  @SuppressWarnings("unchecked")
  void publicarDonacionEnDeposito_PublicaConRoutingKeyDonacionDevuelta() {
    RabbitTemplate rabbitTemplate = mock(RabbitTemplate.class);
    PublicadorService service = new PublicadorService(rabbitTemplate, "donaciones.topic");

    service.publicarDonacionEnDeposito(13L);

    ArgumentCaptor<Map<String, Object>> captor = ArgumentCaptor.forClass(Map.class);
    verify(rabbitTemplate)
        .convertAndSend(eq("donaciones.topic"), eq("donacion.devuelta"), captor.capture());

    assertThat(captor.getValue()).containsEntry("donacionId", 13L);
  }
}

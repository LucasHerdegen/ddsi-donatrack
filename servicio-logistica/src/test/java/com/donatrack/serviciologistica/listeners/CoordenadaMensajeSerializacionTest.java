package com.donatrack.serviciologistica.listeners;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

import com.donatrack.serviciologistica.config.RabbitMQConfig;
import com.donatrack.serviciologistica.domain.transportes.Coordenada;
import com.donatrack.serviciologistica.dtos.coordenadas.CoordenadaMensajeDto;
import com.donatrack.serviciologistica.dtos.coordenadas.SeguimientoDto;
import com.donatrack.serviciologistica.dtos.coordenadas.UbicacionCamionDto;
import com.donatrack.serviciologistica.repositories.CoordenadaRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;

class CoordenadaMensajeSerializacionTest {

  @Test
  void deserializaJsonDelSimuladorSinHeaderTypeIdYGuardaCoordenada() {
    String json = "{\"camionId\":\"6520a0000000000000000001\","
        + "\"latitud\":-34.35611,\"longitud\":-58.41982}";

    MessageProperties props = new MessageProperties();
    props.setContentType(MessageProperties.CONTENT_TYPE_JSON);
    props.setContentEncoding(StandardCharsets.UTF_8.name());
    props.setInferredArgumentType(CoordenadaMensajeDto.class);

    Message message = new Message(json.getBytes(StandardCharsets.UTF_8), props);
    Jackson2JsonMessageConverter converter = new RabbitMQConfig().messageConverter();

    Object resultado = converter.fromMessage(message);

    assertThat(resultado).isInstanceOf(CoordenadaMensajeDto.class);
    CoordenadaMensajeDto dto = (CoordenadaMensajeDto) resultado;
    assertThat(dto.getCamionId()).isEqualTo(new ObjectId("6520a0000000000000000001"));
    assertThat(dto.getLatitud()).isEqualTo(-34.35611);
    assertThat(dto.getLongitud()).isEqualTo(-58.41982);

    CoordenadaRepository repo = Mockito.mock(CoordenadaRepository.class);
    CoordenadaListener listener = new CoordenadaListener(repo);
    listener.recibirCoordenada(dto);

    ArgumentCaptor<Coordenada> captor = ArgumentCaptor.forClass(Coordenada.class);
    verify(repo).guardar(captor.capture());
    assertThat(captor.getValue().getCamionId())
        .isEqualTo(new ObjectId("6520a0000000000000000001"));
    assertThat(captor.getValue().getLatitud()).isEqualTo(-34.35611);
    assertThat(captor.getValue().getLongitud()).isEqualTo(-58.41982);
  }

  @Test
  void coordenadaMensajeDtoPreservaObjectIdEnRoundTripRabbitMq() {
    ObjectId camionId = new ObjectId("6520a0000000000000000003");
    CoordenadaMensajeDto original = new CoordenadaMensajeDto(camionId, -34.48, -58.65);

    Jackson2JsonMessageConverter converter = new RabbitMQConfig().messageConverter();
    Message serialized = converter.toMessage(original, new MessageProperties());
    String rawJson = new String(serialized.getBody(), StandardCharsets.UTF_8);

    assertThat(rawJson).contains("\"camionId\":\"6520a0000000000000000003\"");

    serialized.getMessageProperties().setInferredArgumentType(CoordenadaMensajeDto.class);
    Object deserialized = converter.fromMessage(serialized);

    assertThat(deserialized).isInstanceOf(CoordenadaMensajeDto.class);
    CoordenadaMensajeDto resultado = (CoordenadaMensajeDto) deserialized;
    assertThat(resultado.getCamionId()).isEqualTo(camionId);
    assertThat(resultado.getLatitud()).isEqualTo(-34.48);
    assertThat(resultado.getLongitud()).isEqualTo(-58.65);
  }

  @Test
  void seguimientoDtoYUbicacionCamionDtoSerializanCamionIdComoString() throws Exception {
    ObjectId camionId = new ObjectId("6520a0000000000000000001");
    LocalDateTime ahora = LocalDateTime.of(2026, 11, 3, 15, 0);
    SeguimientoDto seguimiento =
        new SeguimientoDto(11L, camionId, "AB 123 CD", -34.45, -58.65, ahora);
    UbicacionCamionDto ubicacion =
        new UbicacionCamionDto(camionId, "AB 123 CD", -34.45, -58.65, ahora);

    ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());
    assertThat(mapper.writeValueAsString(seguimiento))
        .contains("\"camionId\":\"6520a0000000000000000001\"");
    assertThat(mapper.writeValueAsString(ubicacion))
        .contains("\"camionId\":\"6520a0000000000000000001\"");
  }
}


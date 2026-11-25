package com.donatrack.scriptcamiones.publicador;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.donatrack.scriptcamiones.config.Configuracion;
import com.donatrack.scriptcamiones.dto.CoordenadaMensaje;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class RabbitCoordenadaPublisherTest {

  @Test
  void verificaTopologiaReintentaConexionYPublicaJsonPersistente() throws Exception {
    ConnectionFactory factory = mock(ConnectionFactory.class);
    Connection connection = mock(Connection.class);
    Channel channelInicial = mock(Channel.class);
    Channel channelReabierto = mock(Channel.class);

    when(factory.newConnection(anyString()))
        .thenThrow(new IOException("broker arrancando"))
        .thenReturn(connection);
    when(connection.isOpen()).thenReturn(true);
    when(connection.createChannel()).thenReturn(channelInicial, channelReabierto);
    when(channelInicial.isOpen()).thenReturn(false);
    when(channelReabierto.isOpen()).thenReturn(true);

    ObjectMapper mapper = new ObjectMapper();

    try (RabbitCoordenadaPublisher publisher = RabbitCoordenadaPublisher.conectar(
        factory,
        "coordenadas.exchange",
        "coordenadas.key",
        "coordenadas.queue",
        mapper,
        3,
        5L,
        ms -> {}
    )) {
      verify(channelInicial).exchangeDeclarePassive("coordenadas.exchange");
      verify(channelInicial).queueDeclarePassive("coordenadas.queue");

      publisher.publicar(new CoordenadaMensaje(
          "6520a0000000000000000001", -34.35611, -58.41982));

      ArgumentCaptor<AMQP.BasicProperties> propsCaptor =
          ArgumentCaptor.forClass(AMQP.BasicProperties.class);
      ArgumentCaptor<byte[]> bodyCaptor = ArgumentCaptor.forClass(byte[].class);

      verify(channelReabierto).basicPublish(
          eq("coordenadas.exchange"),
          eq("coordenadas.key"),
          propsCaptor.capture(),
          bodyCaptor.capture()
      );

      assertThat(propsCaptor.getValue().getContentType()).isEqualTo("application/json");
      assertThat(propsCaptor.getValue().getDeliveryMode()).isEqualTo(2);

      JsonNode json = mapper.readTree(new String(bodyCaptor.getValue(), StandardCharsets.UTF_8));
      assertThat(json.get("camionId").asText()).isEqualTo("6520a0000000000000000001");
      assertThat(json.get("latitud").asDouble()).isEqualTo(-34.35611);
      assertThat(json.get("longitud").asDouble()).isEqualTo(-58.41982);
    }

    verify(channelReabierto).close();
    verify(connection).close();
  }

  @Test
  void reintentaPublicacionSiFallaElPrimerEnvio() throws Exception {
    Connection connection = mock(Connection.class);
    Channel channelFallido = mock(Channel.class);
    Channel channelNuevo = mock(Channel.class);

    when(channelFallido.isOpen()).thenReturn(true, false);
    org.mockito.Mockito.doThrow(new IOException("corte fugaz"))
        .when(channelFallido)
        .basicPublish(anyString(), anyString(), any(), any());

    when(connection.createChannel()).thenReturn(channelNuevo);
    when(channelNuevo.isOpen()).thenReturn(true);

    RabbitCoordenadaPublisher publisher = new RabbitCoordenadaPublisher(
        connection,
        channelFallido,
        "coordenadas.exchange",
        "coordenadas.key",
        new ObjectMapper(),
        2,
        1L,
        ms -> {}
    );

    publisher.publicar(new CoordenadaMensaje("6520a0000000000000000001", -34.5, -58.5));

    verify(channelNuevo).basicPublish(
        eq("coordenadas.exchange"),
        eq("coordenadas.key"),
        any(),
        any()
    );
  }

  @Test
  void configuraConnectionFactoryDesdeRabbitUriAmqpsConTls() throws Exception {
    String uri = "amqps://demo_user:demo_pass@broker.cloudamqp.com:5671/demo_vhost";
    Configuracion config = Configuracion.desde(
        k -> null,
        Map.of("RABBIT_URI", uri)::get
    );

    ConnectionFactory factory = RabbitCoordenadaPublisher.crearConnectionFactory(config);

    assertThat(factory.getHost()).isEqualTo("broker.cloudamqp.com");
    assertThat(factory.getPort()).isEqualTo(5671);
    assertThat(factory.getUsername()).isEqualTo("demo_user");
    assertThat(factory.getVirtualHost()).isEqualTo("demo_vhost");
    assertThat(factory.isSSL()).isTrue();
    assertThat(factory.isAutomaticRecoveryEnabled()).isTrue();
  }
}


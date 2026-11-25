package com.donatrack.scriptcamiones.publicador;

import com.donatrack.scriptcamiones.cliente.ClienteRemotoException;
import com.donatrack.scriptcamiones.cliente.Pausa;
import com.donatrack.scriptcamiones.config.Configuracion;
import com.donatrack.scriptcamiones.dto.CoordenadaMensaje;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.AlreadyClosedException;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.util.Objects;
import java.util.concurrent.TimeoutException;
import javax.net.ssl.SSLContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class RabbitCoordenadaPublisher implements CoordenadaPublisher {

  private static final Logger LOG = LoggerFactory.getLogger(RabbitCoordenadaPublisher.class);
  private static final int DEFAULT_MAX_INTENTOS = 3;
  private static final long DEFAULT_BACKOFF_MS = 1000L;

  private final Object lock = new Object();
  private final Connection connection;
  private final String exchange;
  private final String routingKey;
  private final ObjectMapper objectMapper;
  private final int maxIntentosPublicacion;
  private final long backoffMs;
  private final Pausa pausa;
  private Channel channel;

  @SuppressFBWarnings(value = "EI_EXPOSE_REP2", justification = "Conexion AMQP gestionada")
  RabbitCoordenadaPublisher(
      Connection connection,
      Channel channelInicial,
      String exchange,
      String routingKey,
      ObjectMapper objectMapper,
      int maxIntentosPublicacion,
      long backoffMs,
      Pausa pausa
  ) {
    this.connection = Objects.requireNonNull(connection, "connection");
    this.channel = Objects.requireNonNull(channelInicial, "channelInicial");
    this.exchange = Objects.requireNonNull(exchange, "exchange");
    this.routingKey = Objects.requireNonNull(routingKey, "routingKey");
    this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper").copy();
    this.maxIntentosPublicacion = Math.max(1, maxIntentosPublicacion);
    this.backoffMs = Math.max(0L, backoffMs);
    this.pausa = Objects.requireNonNull(pausa, "pausa");
  }

  public static RabbitCoordenadaPublisher conectar(Configuracion config)
      throws ClienteRemotoException {
    ConnectionFactory factory = crearConnectionFactory(config);

    return conectar(
        factory,
        config.rabbitExchange(),
        config.rabbitRoutingKey(),
        config.rabbitQueue(),
        new ObjectMapper(),
        DEFAULT_MAX_INTENTOS,
        DEFAULT_BACKOFF_MS,
        Thread::sleep
    );
  }

  public static RabbitCoordenadaPublisher conectar(
      ConnectionFactory factory,
      String exchange,
      String routingKey,
      String queue,
      ObjectMapper objectMapper,
      int maxIntentos,
      long backoffMs,
      Pausa pausa
  ) throws ClienteRemotoException {
    Objects.requireNonNull(factory, "factory");
    Objects.requireNonNull(exchange, "exchange");
    Objects.requireNonNull(routingKey, "routingKey");
    Objects.requireNonNull(queue, "queue");
    Objects.requireNonNull(objectMapper, "objectMapper");
    Objects.requireNonNull(pausa, "pausa");

    int intentos = Math.max(1, maxIntentos);
    ClienteRemotoException ultimoError = null;

    for (int intento = 1; intento <= intentos; intento++) {
      Connection conn = null;
      try {
        conn = factory.newConnection("script-camiones");
        Channel ch = conn.createChannel();
        ch.exchangeDeclarePassive(exchange);
        ch.queueDeclarePassive(queue);
        return new RabbitCoordenadaPublisher(
            conn, ch, exchange, routingKey, objectMapper, intentos, backoffMs, pausa
        );
      } catch (IOException | TimeoutException ex) {
        cerrarSilenciosamente(conn);
        ultimoError = new ClienteRemotoException(
            "No se pudo conectar o verificar topologia en RabbitMQ ("
                + exchange + " -> " + queue + "): " + ex.getMessage(),
            ex
        );
      }

      if (intento < intentos) {
        long espera = Math.max(0L, backoffMs) * (1L << (intento - 1));
        LOG.warn("Intento {}/{} de conexion a RabbitMQ fallido ({}). Reintentando en {} ms...",
            intento, intentos, ultimoError.getMessage(), espera);
        try {
          if (espera > 0L) {
            pausa.esperarMillis(espera);
          }
        } catch (InterruptedException ie) {
          Thread.currentThread().interrupt();
          throw new ClienteRemotoException("Conexion a RabbitMQ interrumpida", ie);
        }
      }
    }

    throw ultimoError != null
        ? ultimoError
        : new ClienteRemotoException("No se pudo conectar a RabbitMQ");
  }

  static ConnectionFactory crearConnectionFactory(Configuracion config)
      throws ClienteRemotoException {
    Objects.requireNonNull(config, "config");
    ConnectionFactory factory = new ConnectionFactory();
    if (!config.rabbitUri().isEmpty()) {
      try {
        factory.setUri(config.rabbitUri());
        if (factory.isSSL()) {
          factory.useSslProtocol(SSLContext.getDefault());
          factory.enableHostnameVerification();
        }
      } catch (URISyntaxException | NoSuchAlgorithmException | KeyManagementException ex) {
        throw new ClienteRemotoException("Error configurando RABBIT_URI en RabbitMQ", ex);
      }
    } else {
      factory.setHost(config.rabbitHost());
      factory.setPort(config.rabbitPort());
      factory.setUsername(config.rabbitUser());
      factory.setPassword(config.rabbitPass());
    }
    factory.setAutomaticRecoveryEnabled(true);
    factory.setNetworkRecoveryInterval(2000L);
    return factory;
  }

  @Override
  public void publicar(CoordenadaMensaje mensaje) {
    Objects.requireNonNull(mensaje, "mensaje");
    byte[] payload;
    try {
      payload = objectMapper.writeValueAsString(mensaje).getBytes(StandardCharsets.UTF_8);
    } catch (IOException ex) {
      throw new IllegalStateException("Error serializando CoordenadaMensaje", ex);
    }

    AMQP.BasicProperties props = new AMQP.BasicProperties.Builder()
        .contentType("application/json")
        .contentEncoding(StandardCharsets.UTF_8.name())
        .deliveryMode(2)
        .build();

    RuntimeException ultimoError = null;

    for (int intento = 1; intento <= maxIntentosPublicacion; intento++) {
      synchronized (lock) {
        try {
          asegurarCanalAbierto();
          channel.basicPublish(exchange, routingKey, props, payload);
          return;
        } catch (IOException | AlreadyClosedException ex) {
          ultimoError = new IllegalStateException(
              "Error publicando coordenada de camion " + mensaje.camionId(), ex);
        }
      }

      if (intento < maxIntentosPublicacion && backoffMs > 0L) {
        try {
          pausa.esperarMillis(backoffMs);
        } catch (InterruptedException ie) {
          Thread.currentThread().interrupt();
          throw new IllegalStateException("Publicacion en RabbitMQ interrumpida", ie);
        }
      }
    }

    if (ultimoError != null) {
      throw ultimoError;
    }
  }

  private void asegurarCanalAbierto() throws IOException {
    if (channel == null || !channel.isOpen()) {
      channel = connection.createChannel();
    }
  }

  @Override
  public void close() {
    synchronized (lock) {
      if (channel != null && channel.isOpen()) {
        try {
          channel.close();
        } catch (IOException | TimeoutException | AlreadyClosedException ex) {
          LOG.debug("Aviso al cerrar canal RabbitMQ: {}", ex.getMessage());
        }
      }
      cerrarSilenciosamente(connection);
    }
  }

  private static void cerrarSilenciosamente(Connection conn) {
    if (conn != null && conn.isOpen()) {
      try {
        conn.close();
      } catch (IOException | AlreadyClosedException ex) {
        LOG.debug("Aviso al cerrar conexion RabbitMQ: {}", ex.getMessage());
      }
    }
  }
}


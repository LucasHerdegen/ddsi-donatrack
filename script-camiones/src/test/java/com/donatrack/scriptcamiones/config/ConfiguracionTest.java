package com.donatrack.scriptcamiones.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;
import org.junit.jupiter.api.Test;

class ConfiguracionTest {

  @Test
  void usaValoresPorDefectoCuandoNoHayPropiedadesNiVariables() {
    Configuracion config = Configuracion.desde(k -> null, k -> null);

    assertThat(config.logisticaUrl()).isEqualTo("http://localhost:8083");
    assertThat(config.osrmUrl()).isEqualTo("https://router.project-osrm.org");
    assertThat(config.rabbitHost()).isEqualTo("localhost");
    assertThat(config.rabbitPort()).isEqualTo(5672);
    assertThat(config.rabbitUser()).isEqualTo("guest");
    assertThat(config.rabbitPass()).isEqualTo("guest");
    assertThat(config.rabbitExchange()).isEqualTo("coordenadas.exchange");
    assertThat(config.rabbitRoutingKey()).isEqualTo("coordenadas.key");
    assertThat(config.rabbitQueue()).isEqualTo("coordenadas.queue");
    assertThat(config.intervaloMinSegundos()).isEqualTo(2.0);
    assertThat(config.intervaloMaxSegundos()).isEqualTo(5.0);
    assertThat(config.velocidadKmh()).isEqualTo(40.0);
    assertThat(config.velocidadMultiplicador()).isEqualTo(10.0);
    assertThat(config.paradaEsperaSegundos()).isEqualTo(120.0);
    assertThat(config.loop()).isFalse();
    assertThat(config.osrmFallback()).isFalse();
    assertThat(config.rabbitUri()).isEmpty();
    assertThat(config.descripcionConexionRabbit()).isEqualTo("localhost:5672");
  }

  @Test
  void soportaRabbitUriAmqpsRedactaCredenciales() {
    Map<String, String> env = Map.of(
        "RABBIT_URI", "amqps://usuario-demo:clave-super-secreta@lemur.cloudamqp.com/vhost1"
    );

    Configuracion config = Configuracion.desde(k -> null, env::get);

    assertThat(config.rabbitUri())
        .isEqualTo("amqps://usuario-demo:clave-super-secreta@lemur.cloudamqp.com/vhost1");
    assertThat(config.descripcionConexionRabbit())
        .isEqualTo("amqps://***@lemur.cloudamqp.com/vhost1")
        .doesNotContain("clave-super-secreta");
  }

  @Test
  void rechazaRabbitUriConEsquemaInvalido() {
    assertThatThrownBy(() -> Configuracion.desde(
        Map.of("rabbit.uri", "https://no-es-amqp.example.com")::get,
        k -> null
    )).isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void priorizaPropiedadesDelSistemaSobreVariablesDeEntornoYNormalizaUrls() {
    Map<String, String> props = Map.of(
        "logistica.url", "http://127.0.0.1:9090///",
        "velocidad.multiplicador", "25",
        "parada.espera.segundos", "60",
        "loop", "true"
    );
    Map<String, String> env = Map.of(
        "LOGISTICA_URL", "http://ignorado:8083",
        "RABBIT_HOST", "broker-interno",
        "RABBIT_PORT", "5673",
        "OSRM_FALLBACK", "TRUE"
    );

    Configuracion config = Configuracion.desde(props::get, env::get);

    assertThat(config.logisticaUrl()).isEqualTo("http://127.0.0.1:9090");
    assertThat(config.rabbitHost()).isEqualTo("broker-interno");
    assertThat(config.rabbitPort()).isEqualTo(5673);
    assertThat(config.velocidadMultiplicador()).isEqualTo(25.0);
    assertThat(config.paradaEsperaSegundos()).isEqualTo(60.0);
    assertThat(config.loop()).isTrue();
    assertThat(config.osrmFallback()).isTrue();
  }

  @Test
  void rechazaValoresInvalidos() {
    assertThatThrownBy(() -> Configuracion.desde(
        Map.of("intervalo.min.segundos", "6", "intervalo.max.segundos", "3")::get,
        k -> null
    )).isInstanceOf(IllegalArgumentException.class);

    assertThatThrownBy(() -> Configuracion.desde(
        Map.of("velocidad.multiplicador", "0")::get,
        k -> null
    )).isInstanceOf(IllegalArgumentException.class);

    assertThatThrownBy(() -> Configuracion.desde(
        Map.of("rabbit.port", "no-es-numero")::get,
        k -> null
    )).isInstanceOf(IllegalArgumentException.class);

    assertThatThrownBy(() -> Configuracion.desde(
        Map.of("loop", "talvez")::get,
        k -> null
    )).isInstanceOf(IllegalArgumentException.class);
  }
}


package com.donatrack.scriptcamiones.config;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Function;

public record Configuracion(
    String logisticaUrl,
    String osrmUrl,
    String rabbitHost,
    int rabbitPort,
    String rabbitUser,
    String rabbitPass,
    String rabbitExchange,
    String rabbitRoutingKey,
    String rabbitQueue,
    double intervaloMinSegundos,
    double intervaloMaxSegundos,
    double velocidadKmh,
    double velocidadMultiplicador,
    double paradaEsperaSegundos,
    boolean loop,
    boolean osrmFallback,
    String rabbitUri
) {

  public static final String DEFAULT_LOGISTICA_URL = "http://localhost:8083";
  public static final String DEFAULT_OSRM_URL = "https://router.project-osrm.org";
  public static final String DEFAULT_RABBIT_HOST = "localhost";
  public static final int DEFAULT_RABBIT_PORT = 5672;
  public static final String DEFAULT_RABBIT_USER = "guest";
  public static final String DEFAULT_RABBIT_PASS = "guest";
  public static final String DEFAULT_RABBIT_URI = "";
  public static final String DEFAULT_EXCHANGE = "coordenadas.exchange";
  public static final String DEFAULT_ROUTING_KEY = "coordenadas.key";
  public static final String DEFAULT_QUEUE = "coordenadas.queue";
  public static final double DEFAULT_INTERVALO_MIN = 2.0;
  public static final double DEFAULT_INTERVALO_MAX = 5.0;
  public static final double DEFAULT_VELOCIDAD_KMH = 40.0;
  public static final double DEFAULT_MULTIPLICADOR = 10.0;
  public static final double DEFAULT_PARADA_ESPERA = 120.0;
  public static final boolean DEFAULT_LOOP = false;
  public static final boolean DEFAULT_OSRM_FALLBACK = false;

  public Configuracion(
      String logisticaUrl,
      String osrmUrl,
      String rabbitHost,
      int rabbitPort,
      String rabbitUser,
      String rabbitPass,
      String rabbitExchange,
      String rabbitRoutingKey,
      String rabbitQueue,
      double intervaloMinSegundos,
      double intervaloMaxSegundos,
      double velocidadKmh,
      double velocidadMultiplicador,
      double paradaEsperaSegundos
  ) {
    this(
        logisticaUrl,
        osrmUrl,
        rabbitHost,
        rabbitPort,
        rabbitUser,
        rabbitPass,
        rabbitExchange,
        rabbitRoutingKey,
        rabbitQueue,
        intervaloMinSegundos,
        intervaloMaxSegundos,
        velocidadKmh,
        velocidadMultiplicador,
        paradaEsperaSegundos,
        DEFAULT_LOOP,
        DEFAULT_OSRM_FALLBACK,
        DEFAULT_RABBIT_URI
    );
  }

  public Configuracion(
      String logisticaUrl,
      String osrmUrl,
      String rabbitHost,
      int rabbitPort,
      String rabbitUser,
      String rabbitPass,
      String rabbitExchange,
      String rabbitRoutingKey,
      String rabbitQueue,
      double intervaloMinSegundos,
      double intervaloMaxSegundos,
      double velocidadKmh,
      double velocidadMultiplicador,
      double paradaEsperaSegundos,
      boolean loop,
      boolean osrmFallback
  ) {
    this(
        logisticaUrl,
        osrmUrl,
        rabbitHost,
        rabbitPort,
        rabbitUser,
        rabbitPass,
        rabbitExchange,
        rabbitRoutingKey,
        rabbitQueue,
        intervaloMinSegundos,
        intervaloMaxSegundos,
        velocidadKmh,
        velocidadMultiplicador,
        paradaEsperaSegundos,
        loop,
        osrmFallback,
        DEFAULT_RABBIT_URI
    );
  }

  public Configuracion {
    logisticaUrl = normalizarUrl(Objects.requireNonNull(logisticaUrl, "logisticaUrl"));
    osrmUrl = normalizarUrl(Objects.requireNonNull(osrmUrl, "osrmUrl"));
    rabbitHost = requerirNoVacio(rabbitHost, "rabbitHost");
    rabbitUser = Objects.requireNonNull(rabbitUser, "rabbitUser");
    rabbitPass = Objects.requireNonNull(rabbitPass, "rabbitPass");
    rabbitExchange = requerirNoVacio(rabbitExchange, "rabbitExchange");
    rabbitRoutingKey = requerirNoVacio(rabbitRoutingKey, "rabbitRoutingKey");
    rabbitQueue = requerirNoVacio(rabbitQueue, "rabbitQueue");
    rabbitUri = normalizarRabbitUri(rabbitUri);

    if (rabbitPort <= 0 || rabbitPort > 65535) {
      throw new IllegalArgumentException("rabbit.port fuera de rango: " + rabbitPort);
    }
    if (!Double.isFinite(intervaloMinSegundos) || intervaloMinSegundos <= 0.0) {
      throw new IllegalArgumentException("intervalo.min.segundos debe ser > 0");
    }
    if (!Double.isFinite(intervaloMaxSegundos) || intervaloMaxSegundos < intervaloMinSegundos) {
      throw new IllegalArgumentException("intervalo.max.segundos debe ser >= min");
    }
    if (!Double.isFinite(velocidadKmh) || velocidadKmh <= 0.0) {
      throw new IllegalArgumentException("velocidad.kmh debe ser > 0");
    }
    if (!Double.isFinite(velocidadMultiplicador) || velocidadMultiplicador <= 0.0) {
      throw new IllegalArgumentException("velocidad.multiplicador debe ser > 0");
    }
    if (!Double.isFinite(paradaEsperaSegundos) || paradaEsperaSegundos < 0.0) {
      throw new IllegalArgumentException("parada.espera.segundos debe ser >= 0");
    }
  }

  public String descripcionConexionRabbit() {
    if (rabbitUri.isEmpty()) {
      return rabbitHost + ":" + rabbitPort;
    }
    URI uri = URI.create(rabbitUri);
    StringBuilder sb = new StringBuilder();
    sb.append(uri.getScheme()).append("://");
    if (uri.getRawUserInfo() != null) {
      sb.append("***@");
    }
    sb.append(uri.getHost());
    if (uri.getPort() > 0) {
      sb.append(':').append(uri.getPort());
    }
    if (uri.getRawPath() != null && !uri.getRawPath().isEmpty()) {
      sb.append(uri.getRawPath());
    }
    return sb.toString();
  }

  public static Configuracion desdeEntorno() {
    return desde(System::getProperty, System::getenv);
  }

  public static Configuracion desde(
      Function<String, String> propiedades,
      Function<String, String> variablesEntorno
  ) {
    return new Configuracion(
        leerTexto(propiedades, variablesEntorno,
            "logistica.url", "LOGISTICA_URL", DEFAULT_LOGISTICA_URL),
        leerTexto(propiedades, variablesEntorno,
            "osrm.url", "OSRM_URL", DEFAULT_OSRM_URL),
        leerTexto(propiedades, variablesEntorno,
            "rabbit.host", "RABBIT_HOST", DEFAULT_RABBIT_HOST),
        leerEntero(propiedades, variablesEntorno,
            "rabbit.port", "RABBIT_PORT", DEFAULT_RABBIT_PORT),
        leerTexto(propiedades, variablesEntorno,
            "rabbit.user", "RABBIT_USER", DEFAULT_RABBIT_USER),
        leerTexto(propiedades, variablesEntorno,
            "rabbit.pass", "RABBIT_PASS", DEFAULT_RABBIT_PASS),
        leerTexto(propiedades, variablesEntorno,
            "rabbit.exchange", "RABBIT_EXCHANGE", DEFAULT_EXCHANGE),
        leerTexto(propiedades, variablesEntorno,
            "rabbit.routing.key", "RABBIT_ROUTING_KEY", DEFAULT_ROUTING_KEY),
        leerTexto(propiedades, variablesEntorno,
            "rabbit.queue", "RABBIT_QUEUE", DEFAULT_QUEUE),
        leerDecimal(propiedades, variablesEntorno,
            "intervalo.min.segundos", "INTERVALO_MIN_SEGUNDOS", DEFAULT_INTERVALO_MIN),
        leerDecimal(propiedades, variablesEntorno,
            "intervalo.max.segundos", "INTERVALO_MAX_SEGUNDOS", DEFAULT_INTERVALO_MAX),
        leerDecimal(propiedades, variablesEntorno,
            "velocidad.kmh", "VELOCIDAD_KMH", DEFAULT_VELOCIDAD_KMH),
        leerDecimal(propiedades, variablesEntorno,
            "velocidad.multiplicador", "VELOCIDAD_MULTIPLICADOR", DEFAULT_MULTIPLICADOR),
        leerDecimal(propiedades, variablesEntorno,
            "parada.espera.segundos", "PARADA_ESPERA_SEGUNDOS", DEFAULT_PARADA_ESPERA),
        leerBooleano(propiedades, variablesEntorno,
            "loop", "LOOP", DEFAULT_LOOP),
        leerBooleano(propiedades, variablesEntorno,
            "osrm.fallback", "OSRM_FALLBACK", DEFAULT_OSRM_FALLBACK),
        leerTexto(propiedades, variablesEntorno,
            "rabbit.uri", "RABBIT_URI", DEFAULT_RABBIT_URI)
    );
  }

  private static String normalizarRabbitUri(String valor) {
    if (valor == null) {
      return DEFAULT_RABBIT_URI;
    }
    String limpia = valor.trim();
    if (limpia.isEmpty()) {
      return DEFAULT_RABBIT_URI;
    }
    try {
      URI uri = new URI(limpia);
      String esquema = uri.getScheme();
      if (esquema == null
          || (!"amqp".equalsIgnoreCase(esquema) && !"amqps".equalsIgnoreCase(esquema))
          || uri.getHost() == null
          || uri.getHost().isBlank()) {
        throw new IllegalArgumentException(
            "rabbit.uri debe usar esquema amqp:// o amqps:// con host valido");
      }
      return limpia;
    } catch (URISyntaxException ex) {
      throw new IllegalArgumentException("rabbit.uri invalida", ex);
    }
  }

  private static String leerTexto(
      Function<String, String> propiedades,
      Function<String, String> variablesEntorno,
      String clavePropiedad,
      String claveEntorno,
      String valorPorDefecto
  ) {
    String desdePropiedad = propiedades.apply(clavePropiedad);
    if (desdePropiedad != null && !desdePropiedad.isBlank()) {
      return desdePropiedad.trim();
    }
    String desdeEntorno = variablesEntorno.apply(claveEntorno);
    if (desdeEntorno != null && !desdeEntorno.isBlank()) {
      return desdeEntorno.trim();
    }
    return valorPorDefecto;
  }

  private static int leerEntero(
      Function<String, String> propiedades,
      Function<String, String> variablesEntorno,
      String clavePropiedad,
      String claveEntorno,
      int valorPorDefecto
  ) {
    String crudo = leerTexto(propiedades, variablesEntorno, clavePropiedad, claveEntorno, null);
    if (crudo == null) {
      return valorPorDefecto;
    }
    try {
      return Integer.parseInt(crudo);
    } catch (NumberFormatException ex) {
      throw new IllegalArgumentException(
          "Valor entero invalido para " + clavePropiedad + ": " + crudo, ex);
    }
  }

  private static double leerDecimal(
      Function<String, String> propiedades,
      Function<String, String> variablesEntorno,
      String clavePropiedad,
      String claveEntorno,
      double valorPorDefecto
  ) {
    String crudo = leerTexto(propiedades, variablesEntorno, clavePropiedad, claveEntorno, null);
    if (crudo == null) {
      return valorPorDefecto;
    }
    try {
      return Double.parseDouble(crudo);
    } catch (NumberFormatException ex) {
      throw new IllegalArgumentException(
          "Valor numerico invalido para " + clavePropiedad + ": " + crudo, ex);
    }
  }

  private static boolean leerBooleano(
      Function<String, String> propiedades,
      Function<String, String> variablesEntorno,
      String clavePropiedad,
      String claveEntorno,
      boolean valorPorDefecto
  ) {
    String crudo = leerTexto(propiedades, variablesEntorno, clavePropiedad, claveEntorno, null);
    if (crudo == null) {
      return valorPorDefecto;
    }
    String normalizado = crudo.trim().toLowerCase(Locale.ROOT);
    if ("true".equals(normalizado)) {
      return true;
    }
    if ("false".equals(normalizado)) {
      return false;
    }
    throw new IllegalArgumentException(
        "Valor booleano invalido para " + clavePropiedad + ": " + crudo);
  }

  private static String normalizarUrl(String url) {
    String limpia = requerirNoVacio(url, "url");
    while (limpia.endsWith("/")) {
      limpia = limpia.substring(0, limpia.length() - 1);
    }
    return limpia;
  }

  private static String requerirNoVacio(String valor, String nombre) {
    Objects.requireNonNull(valor, nombre);
    String limpio = valor.trim();
    if (limpio.isEmpty()) {
      throw new IllegalArgumentException(nombre + " no puede estar vacio");
    }
    return limpio;
  }
}


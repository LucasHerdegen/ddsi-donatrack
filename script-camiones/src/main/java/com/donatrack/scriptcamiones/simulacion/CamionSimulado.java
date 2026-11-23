package com.donatrack.scriptcamiones.simulacion;

import com.donatrack.scriptcamiones.dto.CoordenadaMensaje;
import com.donatrack.scriptcamiones.modelo.CoordenadaGeo;
import com.donatrack.scriptcamiones.modelo.Trayecto;
import com.donatrack.scriptcamiones.publicador.CoordenadaPublisher;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.Locale;
import java.util.Objects;
import java.util.function.DoubleSupplier;
import java.util.function.LongSupplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class CamionSimulado {

  private static final Logger LOG = LoggerFactory.getLogger(CamionSimulado.class);
  private static final double NANOS_POR_SEGUNDO = 1_000_000_000.0;
  private static final double KMH_A_MPS = 3.6;

  private final String camionId;
  private final String patente;
  private final Trayecto trayecto;
  private final double velocidadEfectivaMps;
  private final double esperaRealPorParadaSegundos;
  private final CoordenadaPublisher publicador;
  private final LongSupplier relojNanos;
  private final DoubleSupplier generadorIntervaloSegundos;
  private final boolean loop;

  private boolean iniciado;
  private boolean terminado;
  private long ultimoTickNanos;
  private double distanciaActualMetros;
  private int indiceProximaParada;
  private double pausaRestanteSegundos;

  @SuppressFBWarnings(value = "EI_EXPOSE_REP2", justification = "Colaboradores inyectados")
  public CamionSimulado(
      String camionId,
      String patente,
      Trayecto trayecto,
      double velocidadKmh,
      double velocidadMultiplicador,
      double paradaEsperaSimuladaSegundos,
      CoordenadaPublisher publicador,
      LongSupplier relojNanos,
      DoubleSupplier generadorIntervaloSegundos
  ) {
    this(
        camionId,
        patente,
        trayecto,
        velocidadKmh,
        velocidadMultiplicador,
        paradaEsperaSimuladaSegundos,
        publicador,
        relojNanos,
        generadorIntervaloSegundos,
        false
    );
  }

  @SuppressFBWarnings(value = "EI_EXPOSE_REP2", justification = "Colaboradores inyectados")
  public CamionSimulado(
      String camionId,
      String patente,
      Trayecto trayecto,
      double velocidadKmh,
      double velocidadMultiplicador,
      double paradaEsperaSimuladaSegundos,
      CoordenadaPublisher publicador,
      LongSupplier relojNanos,
      DoubleSupplier generadorIntervaloSegundos,
      boolean loop
  ) {
    this.camionId = Objects.requireNonNull(camionId, "camionId");
    this.patente = Objects.requireNonNull(patente, "patente");
    this.trayecto = Objects.requireNonNull(trayecto, "trayecto");
    if (velocidadKmh <= 0.0 || velocidadMultiplicador <= 0.0) {
      throw new IllegalArgumentException("La velocidad y el multiplicador deben ser > 0");
    }
    if (paradaEsperaSimuladaSegundos < 0.0) {
      throw new IllegalArgumentException("La espera en parada debe ser >= 0");
    }
    this.velocidadEfectivaMps = (velocidadKmh / KMH_A_MPS) * velocidadMultiplicador;
    this.esperaRealPorParadaSegundos = paradaEsperaSimuladaSegundos / velocidadMultiplicador;
    this.publicador = Objects.requireNonNull(publicador, "publicador");
    this.relojNanos = Objects.requireNonNull(relojNanos, "relojNanos");
    this.generadorIntervaloSegundos =
        Objects.requireNonNull(generadorIntervaloSegundos, "generadorIntervaloSegundos");
    this.loop = loop;
  }

  public synchronized boolean ejecutarTick() {
    if (terminado) {
      return false;
    }

    long ahora = relojNanos.getAsLong();
    if (!iniciado) {
      iniciado = true;
      ultimoTickNanos = ahora;
      distanciaActualMetros = 0.0;
      publicarPosicionActual("salida del deposito");
      return true;
    }

    double deltaSegundos = Math.max(0.0, (ahora - ultimoTickNanos) / NANOS_POR_SEGUNDO);
    ultimoTickNanos = ahora;

    boolean vueltaCompletada = avanzarSegunTiempo(deltaSegundos);

    String estadoLog = describirEstado();
    publicarPosicionActual(estadoLog);

    if (vueltaCompletada) {
      if (loop) {
        LOG.info("Camion {} ({}) completo una vuelta ({} km) — reiniciando en modo loop",
            patente, camionId,
            String.format(Locale.ROOT, "%.2f", trayecto.distanciaTotalMetros() / 1000.0));
        distanciaActualMetros = 0.0;
        indiceProximaParada = 0;
        pausaRestanteSegundos = 0.0;
        terminado = false;
        return true;
      }
      LOG.info("Camion {} ({}) regreso al deposito y completo su ruta ({} km)",
          patente, camionId,
          String.format(Locale.ROOT, "%.2f", trayecto.distanciaTotalMetros() / 1000.0));
      return false;
    }

    return true;
  }

  private boolean avanzarSegunTiempo(double deltaSegundos) {
    double restante = deltaSegundos;

    if (pausaRestanteSegundos > 0.0) {
      if (restante < pausaRestanteSegundos) {
        pausaRestanteSegundos -= restante;
        return false;
      }
      restante -= pausaRestanteSegundos;
      pausaRestanteSegundos = 0.0;
    }

    if (restante <= 0.0) {
      return false;
    }

    int totalParadas = trayecto.distanciasParadas().size();
    if (indiceProximaParada < totalParadas) {
      double distanciaParada = trayecto.distanciasParadas().get(indiceProximaParada);
      double avance = velocidadEfectivaMps * restante;
      if (distanciaActualMetros + avance >= distanciaParada) {
        distanciaActualMetros = distanciaParada;
        indiceProximaParada++;
        pausaRestanteSegundos = esperaRealPorParadaSegundos;
        LOG.info("Camion {} ({}) arribo a parada {}/{} (espera real: {} s)",
            patente, camionId, indiceProximaParada, totalParadas,
            String.format(Locale.ROOT, "%.1f", esperaRealPorParadaSegundos));
      } else {
        distanciaActualMetros += avance;
      }
      return false;
    }

    double total = trayecto.distanciaTotalMetros();
    double nuevaDistancia = distanciaActualMetros + velocidadEfectivaMps * restante;
    if (nuevaDistancia >= total) {
      distanciaActualMetros = total;
      terminado = !loop;
      return true;
    }
    distanciaActualMetros = nuevaDistancia;
    return false;
  }

  private void publicarPosicionActual(String detalle) {
    CoordenadaGeo posicion = trayecto.posicionEn(distanciaActualMetros);
    CoordenadaMensaje mensaje = new CoordenadaMensaje(
        camionId,
        posicion.latitud(),
        posicion.longitud()
    );
    publicador.publicar(mensaje);
    LOG.info("Camion {} ({}) -> lat={}, lon={} [{}]",
        patente, camionId,
        String.format(Locale.ROOT, "%.6f", posicion.latitud()),
        String.format(Locale.ROOT, "%.6f", posicion.longitud()),
        detalle);
  }

  private String describirEstado() {
    if (terminado) {
      return "en deposito (finalizado)";
    }
    if (distanciaActualMetros >= trayecto.distanciaTotalMetros()) {
      return "en deposito (reiniciando vuelta)";
    }
    if (pausaRestanteSegundos > 0.0) {
      return "detenido en parada " + indiceProximaParada;
    }
    return String.format(Locale.ROOT, "avance %.0f/%.0f m",
        distanciaActualMetros, trayecto.distanciaTotalMetros());
  }

  public long siguienteEsperaMillis() {
    double segundos = generadorIntervaloSegundos.getAsDouble();
    return Math.max(1L, Math.round(segundos * 1000.0));
  }

  public synchronized boolean haTerminado() {
    return terminado;
  }

  public String camionId() {
    return camionId;
  }

  public String patente() {
    return patente;
  }
}


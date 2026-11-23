package com.donatrack.scriptcamiones;

import com.donatrack.scriptcamiones.cliente.ClienteRemotoException;
import com.donatrack.scriptcamiones.cliente.OsrmClient;
import com.donatrack.scriptcamiones.cliente.RutasClient;
import com.donatrack.scriptcamiones.config.Configuracion;
import com.donatrack.scriptcamiones.dto.RutaDiariaDto;
import com.donatrack.scriptcamiones.publicador.CoordenadaPublisher;
import com.donatrack.scriptcamiones.publicador.RabbitCoordenadaPublisher;
import com.donatrack.scriptcamiones.simulacion.SimuladorFlota;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Main {

  private static final Logger LOG = LoggerFactory.getLogger(Main.class);

  private Main() {
  }

  @SuppressFBWarnings(value = "DM_EXIT", justification = "Punto de entrada CLI")
  public static void main(String[] args) {
    int codigoSalida = ejecutarAplicacion();
    if (codigoSalida != 0) {
      System.exit(codigoSalida);
    }
  }

  static int ejecutarAplicacion() {
    Configuracion config;
    try {
      config = Configuracion.desdeEntorno();
    } catch (IllegalArgumentException ex) {
      LOG.error("Configuracion invalida: {}", ex.getMessage());
      return 1;
    }

    LOG.info(
        "Iniciando script-camiones | logistica={} | osrm={} | rabbit={}:{} | vel={} km/h x{} "
            + "| loop={} | osrmFallback={}",
        config.logisticaUrl(), config.osrmUrl(), config.rabbitHost(), config.rabbitPort(),
        config.velocidadKmh(), config.velocidadMultiplicador(), config.loop(),
        config.osrmFallback());

    RutasClient rutasClient = new RutasClient(config.logisticaUrl());
    List<RutaDiariaDto> rutas;
    try {
      rutas = rutasClient.obtenerRutasDeHoy();
    } catch (ClienteRemotoException ex) {
      LOG.error("No se pudieron obtener las rutas del dia desde servicio-logistica: {}",
          ex.getMessage());
      return 1;
    }

    if (rutas.isEmpty()) {
      LOG.error("servicio-logistica devolvio 0 rutas asignadas para hoy");
      return 1;
    }

    LOG.info("Se obtuvieron {} rutas del dia desde servicio-logistica", rutas.size());

    try (CoordenadaPublisher publisher = RabbitCoordenadaPublisher.conectar(config)) {
      OsrmClient osrmClient = new OsrmClient(config.osrmUrl());
      SimuladorFlota simulador = new SimuladorFlota(config, osrmClient, publisher);

      Thread shutdownHook = new Thread(() -> {
        LOG.info("Senal de cierre recibida — deteniendo simulacion...");
        simulador.detener();
      }, "script-camiones-shutdown");
      Runtime.getRuntime().addShutdownHook(shutdownHook);

      try {
        int simulados = simulador.ejecutar(rutas);
        if (simulados == 0) {
          return 1;
        }
        LOG.info("Simulacion completada exitosamente para {} camiones", simulados);
        return 0;
      } finally {
        quitarShutdownHookSilenciosamente(shutdownHook);
      }
    } catch (ClienteRemotoException ex) {
      LOG.error("Error de infraestructura RabbitMQ: {}", ex.getMessage());
      return 1;
    } catch (InterruptedException ex) {
      Thread.currentThread().interrupt();
      LOG.warn("Simulacion interrumpida");
      return 130;
    }
  }

  private static void quitarShutdownHookSilenciosamente(Thread hook) {
    try {
      Runtime.getRuntime().removeShutdownHook(hook);
    } catch (IllegalStateException expected) {
      // La JVM ya se esta apagando; es el flujo esperado en SIGINT.
    }
  }
}

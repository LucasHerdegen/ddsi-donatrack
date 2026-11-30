package com.donatrack.scriptcamiones.simulacion;

import com.donatrack.scriptcamiones.cliente.ClienteRemotoException;
import com.donatrack.scriptcamiones.cliente.OsrmClient;
import com.donatrack.scriptcamiones.cliente.Pausa;
import com.donatrack.scriptcamiones.config.Configuracion;
import com.donatrack.scriptcamiones.dto.ParadaRutaDto;
import com.donatrack.scriptcamiones.dto.PuntoDto;
import com.donatrack.scriptcamiones.dto.RutaDiariaDto;
import com.donatrack.scriptcamiones.modelo.CoordenadaGeo;
import com.donatrack.scriptcamiones.modelo.Trayecto;
import com.donatrack.scriptcamiones.publicador.CoordenadaPublisher;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.DoubleSupplier;
import java.util.function.LongSupplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class SimuladorFlota {

  private static final Logger LOG = LoggerFactory.getLogger(SimuladorFlota.class);
  private static final long PAUSA_ENTRE_CONSULTAS_OSRM_MS = 1100L;

  private final Configuracion configuracion;
  private final OsrmClient osrmClient;
  private final CoordenadaPublisher publicador;
  private final Pausa pausaEntreRutas;
  private final LongSupplier relojNanos;
  private final DoubleSupplier generadorIntervaloSegundos;
  private final AtomicBoolean detenido = new AtomicBoolean(false);
  private volatile ScheduledExecutorService schedulerActivo;

  public SimuladorFlota(
      Configuracion configuracion,
      OsrmClient osrmClient,
      CoordenadaPublisher publicador
  ) {
    this(
        configuracion,
        osrmClient,
        publicador,
        Thread::sleep,
        System::nanoTime,
        () -> generarIntervaloAleatorio(
            configuracion.intervaloMinSegundos(),
            configuracion.intervaloMaxSegundos()
        )
    );
  }

  @SuppressFBWarnings(value = "EI_EXPOSE_REP2", justification = "Colaboradores inyectados")
  public SimuladorFlota(
      Configuracion configuracion,
      OsrmClient osrmClient,
      CoordenadaPublisher publicador,
      Pausa pausaEntreRutas,
      LongSupplier relojNanos,
      DoubleSupplier generadorIntervaloSegundos
  ) {
    this.configuracion = Objects.requireNonNull(configuracion, "configuracion");
    this.osrmClient = Objects.requireNonNull(osrmClient, "osrmClient");
    this.publicador = Objects.requireNonNull(publicador, "publicador");
    this.pausaEntreRutas = Objects.requireNonNull(pausaEntreRutas, "pausaEntreRutas");
    this.relojNanos = Objects.requireNonNull(relojNanos, "relojNanos");
    this.generadorIntervaloSegundos =
        Objects.requireNonNull(generadorIntervaloSegundos, "generadorIntervaloSegundos");
  }

  public List<CamionSimulado> prepararCamiones(List<RutaDiariaDto> rutas)
      throws InterruptedException {
    Objects.requireNonNull(rutas, "rutas");
    List<RutaDiariaDto> rutasConsolidadas = consolidarRutasPorCamion(rutas);
    List<CamionSimulado> camiones = new ArrayList<>();
    boolean primeraConsultaOsrm = true;

    for (RutaDiariaDto ruta : rutasConsolidadas) {
      if (detenido.get()) {
        break;
      }
      if (ruta.paradas().isEmpty()) {
        LOG.warn("Omitiendo camion {} ({}): no tiene paradas asignadas",
            ruta.patente(), ruta.camionId());
        continue;
      }

      if (!primeraConsultaOsrm) {
        pausaEntreRutas.esperarMillis(PAUSA_ENTRE_CONSULTAS_OSRM_MS);
      }
      primeraConsultaOsrm = false;

      try {
        Trayecto trayecto = osrmClient.obtenerTrayectoPorCalles(ruta);
        camiones.add(crearCamionSimulado(ruta, trayecto));
        LOG.info("Ruta vial lista para camion {} ({}): {} paradas, {} vertices",
            ruta.patente(), ruta.camionId(), ruta.paradas().size(), trayecto.vertices().size());
      } catch (ClienteRemotoException ex) {
        if (configuracion.osrmFallback()) {
          LOG.warn("OSRM fallo para camion {} ({}): {}. Usando trayecto interpolado",
              ruta.patente(), ruta.camionId(), ex.getMessage());
          Trayecto trayectoInterpolado = construirTrayectoInterpolado(ruta);
          camiones.add(crearCamionSimulado(ruta, trayectoInterpolado));
        } else {
          LOG.error("Omitiendo camion {} ({}) — OSRM fallo y no se degrada a linea recta: {}",
              ruta.patente(), ruta.camionId(), ex.getMessage());
        }
      }
    }

    return List.copyOf(camiones);
  }

  static List<RutaDiariaDto> consolidarRutasPorCamion(List<RutaDiariaDto> rutas) {
    Map<String, List<RutaDiariaDto>> agrupadas = new LinkedHashMap<>();
    for (RutaDiariaDto ruta : rutas) {
      if (ruta == null || ruta.camionId() == null || ruta.camionId().isBlank()) {
        LOG.warn("Omitiendo ruta sin camionId valido");
        continue;
      }
      String camionId = ruta.camionId().trim();
      agrupadas.computeIfAbsent(camionId, ignored -> new ArrayList<>()).add(ruta);
    }

    List<RutaDiariaDto> resultado = new ArrayList<>(agrupadas.size());
    for (Map.Entry<String, List<RutaDiariaDto>> entry : agrupadas.entrySet()) {
      String camionId = entry.getKey();
      List<RutaDiariaDto> rutasCamion = entry.getValue();
      if (rutasCamion.size() == 1) {
        resultado.add(rutasCamion.get(0));
        continue;
      }

      RutaDiariaDto primera = rutasCamion.get(0);
      String patente = primera.patente();
      PuntoDto deposito = primera.deposito();
      List<ParadaRutaDto> paradasConsolidadas = new ArrayList<>();
      Set<String> coordenadasVistas = new HashSet<>();
      int numeroParada = 1;

      for (RutaDiariaDto ruta : rutasCamion) {
        if ((patente == null || patente.isBlank()) && ruta.patente() != null) {
          patente = ruta.patente();
        }
        if (deposito == null && ruta.deposito() != null) {
          deposito = ruta.deposito();
        }
        List<ParadaRutaDto> paradasOrdenadas = ruta.paradas().stream()
            .filter(Objects::nonNull)
            .sorted(Comparator.comparingInt(ParadaRutaDto::numero))
            .toList();
        for (ParadaRutaDto parada : paradasOrdenadas) {
          String claveCoord = String.format(
              Locale.ROOT, "%.6f,%.6f", parada.latitud(), parada.longitud());
          if (!coordenadasVistas.add(claveCoord)) {
            continue;
          }
          paradasConsolidadas.add(new ParadaRutaDto(
              numeroParada++,
              parada.direccion(),
              parada.latitud(),
              parada.longitud()
          ));
        }
      }

      LOG.warn(
          "Se recibieron {} rutas para el camion {} ({}); consolidando en una unica ruta con {} "
              + "paradas",
          rutasCamion.size(), patente, camionId, paradasConsolidadas.size());
      resultado.add(new RutaDiariaDto(camionId, patente, deposito, paradasConsolidadas));
    }

    return List.copyOf(resultado);
  }

  private CamionSimulado crearCamionSimulado(RutaDiariaDto ruta, Trayecto trayecto) {
    return new CamionSimulado(
        ruta.camionId(),
        ruta.patente(),
        trayecto,
        configuracion.velocidadKmh(),
        configuracion.velocidadMultiplicador(),
        configuracion.paradaEsperaSegundos(),
        publicador,
        relojNanos,
        generadorIntervaloSegundos,
        configuracion.loop()
    );
  }

  static Trayecto construirTrayectoInterpolado(RutaDiariaDto ruta) {
    PuntoDto deposito = Objects.requireNonNull(ruta.deposito(), "ruta.deposito");
    CoordenadaGeo coordDeposito = new CoordenadaGeo(deposito.latitud(), deposito.longitud());

    List<ParadaRutaDto> paradasOrdenadas = ruta.paradas().stream()
        .sorted(Comparator.comparingInt(ParadaRutaDto::numero))
        .toList();

    List<CoordenadaGeo> puntosClave = new ArrayList<>();
    puntosClave.add(coordDeposito);
    for (ParadaRutaDto parada : paradasOrdenadas) {
      puntosClave.add(new CoordenadaGeo(parada.latitud(), parada.longitud()));
    }
    puntosClave.add(coordDeposito);

    List<CoordenadaGeo> vertices = new ArrayList<>();
    vertices.add(coordDeposito);
    List<Double> distanciasParadas = new ArrayList<>();
    double distanciaAcumulada = 0.0;

    for (int i = 0; i < puntosClave.size() - 1; i++) {
      CoordenadaGeo origen = puntosClave.get(i);
      CoordenadaGeo destino = puntosClave.get(i + 1);
      double distanciaTramo = origen.distanciaMetrosA(destino);

      if (distanciaTramo > 0.0) {
        int pasos = (int) Math.max(10L, Math.min(200L, Math.ceil(distanciaTramo / 200.0)));
        for (int paso = 1; paso <= pasos; paso++) {
          CoordenadaGeo punto = (paso == pasos)
              ? destino
              : origen.interpolarHacia(destino, (double) paso / pasos);
          CoordenadaGeo anterior = vertices.get(vertices.size() - 1);
          distanciaAcumulada += anterior.distanciaMetrosA(punto);
          vertices.add(punto);
        }
      }

      if (i < paradasOrdenadas.size()) {
        distanciasParadas.add(distanciaAcumulada);
      }
    }

    if (vertices.size() < 2) {
      vertices.add(coordDeposito);
    }

    return new Trayecto(vertices, distanciasParadas);
  }

  public int ejecutar(List<RutaDiariaDto> rutas) throws InterruptedException {
    List<CamionSimulado> camiones = prepararCamiones(rutas);
    if (camiones.isEmpty()) {
      LOG.error("Ningun camion pudo iniciar simulacion con ruta vial valida");
      return 0;
    }

    int hilos = Math.max(1, Math.min(camiones.size(), 8));
    ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(hilos, runnable -> {
      Thread hilo = new Thread(runnable);
      hilo.setName("simulador-camion-" + hilo.threadId());
      return hilo;
    });
    this.schedulerActivo = scheduler;

    CountDownLatch latch = new CountDownLatch(camiones.size());

    try {
      for (CamionSimulado camion : camiones) {
        programarSiguienteTick(scheduler, camion, latch);
      }
      latch.await();
    } finally {
      scheduler.shutdownNow();
      boolean terminadoLimpio = scheduler.awaitTermination(5, TimeUnit.SECONDS);
      if (!terminadoLimpio) {
        LOG.warn("El pool de simulacion tardo mas de 5 s en detenerse");
      }
    }

    return camiones.size();
  }

  private void programarSiguienteTick(
      ScheduledExecutorService scheduler,
      CamionSimulado camion,
      CountDownLatch latch
  ) {
    if (detenido.get()) {
      latch.countDown();
      return;
    }
    long esperaMs = camion.siguienteEsperaMillis();
    try {
      scheduler.schedule(
          () -> ejecutarPasoCamion(scheduler, camion, latch),
          esperaMs,
          TimeUnit.MILLISECONDS
      );
    } catch (RejectedExecutionException ex) {
      latch.countDown();
    }
  }

  private void ejecutarPasoCamion(
      ScheduledExecutorService scheduler,
      CamionSimulado camion,
      CountDownLatch latch
  ) {
    if (detenido.get()) {
      latch.countDown();
      return;
    }
    boolean continuar = false;
    try {
      continuar = camion.ejecutarTick();
    } catch (RuntimeException ex) {
      LOG.error("Fallo inesperado en camion {} ({}): {}",
          camion.patente(), camion.camionId(), ex.getMessage(), ex);
    }

    if (continuar && !detenido.get()) {
      programarSiguienteTick(scheduler, camion, latch);
    } else {
      latch.countDown();
    }
  }

  public void detener() {
    detenido.set(true);
    ScheduledExecutorService scheduler = this.schedulerActivo;
    if (scheduler != null) {
      scheduler.shutdownNow();
    }
  }

  static double generarIntervaloAleatorio(double min, double max) {
    if (min >= max) {
      return min;
    }
    return ThreadLocalRandom.current().nextDouble(min, max);
  }
}

